package com.teddy_blue.Services;

import java.io.ByteArrayOutputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Set;

/**
 * Retire d'une photo tout ce qui n'est pas l'image : position GPS, appareil,
 * date, commentaires, video jointe. L'image elle-meme n'est pas recompressee.
 * Seuls les blocs connus et utiles a l'affichage sont recopies.
 */
final class PhotoCleaner {

    /** Blocs PNG utiles a l'affichage ; les textes et l'Exif n'en font pas partie. */
    private static final Set<String> PNG_CHUNKS = Set.of("IHDR", "PLTE", "IDAT", "IEND", "tRNS", "cHRM", "gAMA",
	    "iCCP", "sBIT", "sRGB", "cICP", "bKGD", "pHYs", "acTL", "fcTL", "fdAT");
    private static final int PNG_SIGNATURE = 8;
    private static final int ORIENTATION_TAG = 0x0112;

    private PhotoCleaner() {
    }

    static byte[] clean(byte[] photo, String format) {
	try {
	    return switch (format) {
	    case "jpeg" -> cleanJpeg(photo);
	    case "png" -> cleanPng(photo);
	    case "gif" -> cleanGif(photo);
	    default -> throw new InvalidImageException();
	    };
	} catch (IndexOutOfBoundsException | IllegalArgumentException ex) {
	    // Fichier tronque ou incoherent
	    throw new InvalidImageException();
	}
    }

    // --- JPEG ---

    private static byte[] cleanJpeg(byte[] in) {
	ByteArrayOutputStream out = new ByteArrayOutputStream(in.length);
	out.write(in, 0, 2);
	int orientation = 1;
	boolean headerDone = false;
	int pos = 2;
	while (true) {
	    if (u8(in, pos) != 0xFF) {
		throw new InvalidImageException();
	    }
	    int marker = u8(in, pos + 1);
	    if (marker == 0xFF) { // octet de remplissage
		pos++;
		continue;
	    }
	    if (marker == 0xD9) { // fin de l'image : la suite du fichier est ignoree
		out.write(in, pos, 2);
		return out.toByteArray();
	    }
	    int end = checkedEnd(in, pos + 2, u16(in, pos + 2));
	    if ((marker == 0xE1) && startsWith(in, pos + 4, "Exif")) {
		orientation = readOrientation(Arrays.copyOfRange(in, pos + 10, end));
	    }
	    boolean metadata = (marker >= 0xE0 && marker <= 0xEF) || (marker == 0xFE);
	    if (!metadata && !headerDone) {
		headerDone = true;
		if (orientation != 1) {
		    writeOrientation(out, orientation);
		}
	    }
	    boolean useful = (marker == 0xE0 && startsWith(in, pos + 4, "JFIF\0"))
		    || (marker == 0xE2 && startsWith(in, pos + 4, "ICC_PROFILE")) // couleurs
		    || (marker == 0xEE && startsWith(in, pos + 4, "Adobe")); // couleurs
	    if (!metadata || useful) {
		out.write(in, pos, end - pos);
	    }
	    pos = end;
	    if (marker == 0xDA) { // donnees de l'image, jusqu'au prochain vrai marqueur
		int start = pos;
		while (u8(in, pos) != 0xFF || u8(in, pos + 1) == 0
			|| (u8(in, pos + 1) >= 0xD0 && u8(in, pos + 1) <= 0xD7)) {
		    pos++;
		}
		out.write(in, start, pos - start);
	    }
	}
    }

    /** Sens de la photo (1 a 8), sans lequel elle s'afficherait couchee. */
    private static int readOrientation(byte[] tiff) {
	try {
	    ByteBuffer buffer = ByteBuffer.wrap(tiff);
	    buffer.order(tiff[0] == 'I' ? ByteOrder.LITTLE_ENDIAN : ByteOrder.BIG_ENDIAN);
	    int directory = buffer.getInt(4);
	    int entries = Short.toUnsignedInt(buffer.getShort(directory));
	    for (int i = 0; i < entries; i++) {
		int entry = directory + 2 + i * 12;
		if (Short.toUnsignedInt(buffer.getShort(entry)) == ORIENTATION_TAG) {
		    int value = buffer.getShort(entry + 8);
		    return (value >= 1 && value <= 8) ? value : 1;
		}
	    }
	} catch (IndexOutOfBoundsException ex) {
	    // Exif illisible : on s'en passe
	}
	return 1;
    }

    /** Ecrit un Exif neuf qui ne contient que le sens de la photo. */
    private static void writeOrientation(ByteArrayOutputStream out, int orientation) {
	ByteBuffer segment = ByteBuffer.allocate(36);
	segment.putShort((short) 0xFFE1).putShort((short) 34);
	segment.put("Exif\0\0MM".getBytes(StandardCharsets.US_ASCII)).putShort((short) 42).putInt(8);
	segment.putShort((short) 1).putShort((short) ORIENTATION_TAG).putShort((short) 3).putInt(1);
	segment.putShort((short) orientation).putShort((short) 0).putInt(0);
	out.writeBytes(segment.array());
    }

    // --- PNG ---

    private static byte[] cleanPng(byte[] in) {
	ByteArrayOutputStream out = new ByteArrayOutputStream(in.length);
	out.write(in, 0, PNG_SIGNATURE);
	int pos = PNG_SIGNATURE;
	while (true) {
	    int length = ByteBuffer.wrap(in).getInt(pos);
	    if (length < 0) {
		throw new InvalidImageException();
	    }
	    String type = new String(in, pos + 4, 4, StandardCharsets.US_ASCII);
	    int end = checkedEnd(in, pos + 12, length);
	    if (PNG_CHUNKS.contains(type)) {
		out.write(in, pos, end - pos);
	    }
	    if (type.equals("IEND")) {
		return out.toByteArray();
	    }
	    pos = end;
	}
    }

    // --- GIF ---

    private static byte[] cleanGif(byte[] in) {
	ByteArrayOutputStream out = new ByteArrayOutputStream(in.length);
	int pos = 13 + colorTable(u8(in, 10));
	out.write(in, 0, pos);
	while (true) {
	    int start = pos;
	    int block = u8(in, pos);
	    if (block == 0x3B) { // fin
		out.write(block);
		return out.toByteArray();
	    }
	    boolean useful;
	    if (block == 0x2C) { // image
		pos = endOfSubBlocks(in, pos + 10 + colorTable(u8(in, pos + 9)) + 1);
		useful = true;
	    } else if (block == 0x21) { // extension : seules l'animation et la transparence servent
		int label = u8(in, pos + 1);
		useful = (label == 0xF9) || (label == 0xFF && startsWith(in, pos + 3, "NETSCAPE2.0"));
		pos = endOfSubBlocks(in, pos + 2);
	    } else {
		throw new InvalidImageException();
	    }
	    if (useful) {
		out.write(in, start, pos - start);
	    }
	}
    }

    private static int colorTable(int flags) {
	return (flags & 0x80) == 0 ? 0 : 3 << ((flags & 7) + 1);
    }

    private static int endOfSubBlocks(byte[] in, int pos) {
	int current = pos;
	while (u8(in, current) != 0) {
	    current += u8(in, current) + 1;
	}
	return current + 1;
    }

    // --- Lecture ---

    private static int u8(byte[] in, int pos) {
	return in[pos] & 0xFF;
    }

    private static int u16(byte[] in, int pos) {
	return (u8(in, pos) << 8) | u8(in, pos + 1);
    }

    private static int checkedEnd(byte[] in, int pos, int length) {
	if (length > in.length - pos) {
	    throw new InvalidImageException();
	}
	return pos + length;
    }

    private static boolean startsWith(byte[] in, int pos, String text) {
	byte[] expected = text.getBytes(StandardCharsets.US_ASCII);
	return (in.length - pos >= expected.length)
		&& Arrays.equals(in, pos, pos + expected.length, expected, 0, expected.length);
    }
}
