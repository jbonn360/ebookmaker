package com.nomadbooks.utils;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Base64;

import org.springframework.lang.NonNull;

public class Utils {
	public String generateImageData(@NonNull final ByteArrayOutputStream baos) throws IOException {		
		final String formatPart = "data:image/jpg;base64,";
		
		return formatPart + Base64.getEncoder().encodeToString(baos.toByteArray());
		
	}
}
