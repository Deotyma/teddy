package com.teddy_blue.Services;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import jakarta.annotation.PostConstruct;

@Component
class FileStorage {

    private static final Map<String, String> TYPES;
    static {
	TYPES = new HashMap<>();
	TYPES.put(MediaType.IMAGE_GIF_VALUE, "gif");
	TYPES.put(MediaType.IMAGE_JPEG_VALUE, "jpeg");
	TYPES.put(MediaType.IMAGE_PNG_VALUE, "png");
    }

    @Value("${teddy_blue_api.uploads.location}")
    private String uploadDir;

    private Path uploadPath;

    FileStorage() {
	
    }

    @PostConstruct
    private void init() {
	this.uploadPath = Paths.get(uploadDir);
    }

    String store(MultipartFile file, String baseName) {
	String contentType = file.getContentType();
	checkContent(file, TYPES.get(contentType));
	String fullName = String.format("%s.%s", baseName,
		TYPES.get(contentType));
	Path target = uploadPath.resolve(fullName);
	try (InputStream in = file.getInputStream()) {
	    Files.copy(in, target, StandardCopyOption.REPLACE_EXISTING);
	    return fullName;
	} catch (IOException ex) {
	    throw new RuntimeException(ex);
	}
    }

    /** Lit l'en-tete du fichier : il doit etre une image du format annonce. */
    private static void checkContent(MultipartFile file, String expected) {
	try (InputStream in = file.getInputStream();
		ImageInputStream image = ImageIO.createImageInputStream(in)) {
	    Iterator<ImageReader> readers = ImageIO.getImageReaders(image);
	    if (!readers.hasNext()) {
		throw new InvalidImageException();
	    }
	    ImageReader reader = readers.next();
	    try {
		reader.setInput(image);
		if (!reader.getFormatName().equalsIgnoreCase(expected) || (reader.getWidth(0) <= 0)) {
		    throw new InvalidImageException();
		}
	    } finally {
		reader.dispose();
	    }
	} catch (IOException ex) {
	    throw new InvalidImageException();
	}
    }

    void delete(String fullName) {
	if (fullName == null) {
	    return;
	}
	Path target = uploadPath.resolve(fullName);
	try {
	    Files.deleteIfExists(target);
	} catch (IOException ex) {
	    throw new RuntimeException(ex);
	}
    }

    String replace(MultipartFile file, String baseName, String original) {
	String newFullName = store(file, baseName);
	delete(original);
	return newFullName;
    }
}
