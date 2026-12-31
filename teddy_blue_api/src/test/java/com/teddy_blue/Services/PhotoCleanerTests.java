package com.teddy_blue.Services;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class PhotoCleanerTests {

    /** Exif neuf attendu : le sens de la photo (6 = a tourner) et rien d'autre. */
    private static final int MINIMAL_EXIF_LENGTH = 34;

    private static byte[] read(String name) throws IOException {
	return Files.readAllBytes(Path.of("src/test/resources/photos", name));
    }

    private static String text(byte[] bytes) {
	return new String(bytes, StandardCharsets.ISO_8859_1);
    }

    @ParameterizedTest
    @CsvSource({ "gps.jpg,jpeg", "progressive.jpg,jpeg", "gps.png,png", "commentaire.gif,gif" })
    void removesPrivateDataButNotAPixel(String name, String format) throws IOException {
	byte[] before = read(name);
	assertTrue(text(before).contains("SECRET"), "la photo de test doit contenir des donnees privees");
	byte[] after = PhotoCleaner.clean(before, format);
	assertFalse(text(after).contains("SECRET"));
	assertArrayEquals(pixels(before), pixels(after));
    }

    @ParameterizedTest
    @CsvSource({ "gps.jpg", "progressive.jpg" })
    void keepsTheOrientationOnly(String name) throws IOException {
	byte[] after = PhotoCleaner.clean(read(name), "jpeg");
	int exif = text(after).indexOf("Exif\0\0");
	assertEquals(exif, text(after).lastIndexOf("Exif\0\0"));
	assertEquals(MINIMAL_EXIF_LENGTH, ((after[exif - 2] & 0xFF) << 8) | (after[exif - 1] & 0xFF));
	assertEquals(6, after[exif + 25]);
    }

    @Test
    void animationIsKept() throws IOException {
	try (ImageInputStream in = ImageIO.createImageInputStream(
		new ByteArrayInputStream(PhotoCleaner.clean(read("commentaire.gif"), "gif")))) {
	    ImageReader reader = ImageIO.getImageReaders(in).next();
	    reader.setInput(in);
	    assertEquals(2, reader.getNumImages(true));
	    reader.dispose();
	}
    }

    @ParameterizedTest
    @CsvSource({ "gps.jpg,jpeg", "gps.png,png", "commentaire.gif,gif" })
    void truncatedPhotoIsRefusedCleanly(String name, String format) throws IOException {
	byte[] full = PhotoCleaner.clean(read(name), format);
	for (int length = 16; length < full.length; length += 7) {
	    byte[] cut = Arrays.copyOf(full, length);
	    assertThrows(InvalidImageException.class, () -> PhotoCleaner.clean(cut, format));
	}
    }

    private static int[] pixels(byte[] photo) throws IOException {
	BufferedImage image = ImageIO.read(new ByteArrayInputStream(photo));
	return image.getRGB(0, 0, image.getWidth(), image.getHeight(), null, 0, image.getWidth());
    }
}
