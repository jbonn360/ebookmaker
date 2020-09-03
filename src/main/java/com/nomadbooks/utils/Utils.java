package com.nomadbooks.utils;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Base64;
import java.util.Dictionary;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import org.apache.commons.io.FilenameUtils;
import org.springframework.lang.NonNull;

import com.nomadbooks.model.ScreenSize;

public class Utils {

	public String generateImageData(@NonNull final ByteArrayOutputStream baos) throws IOException {
		final String formatPart = "data:image/jpg;base64,";

		return formatPart + Base64.getEncoder().encodeToString(baos.toByteArray());

	}

	public Map<String, ScreenSize> getDeviceScreenSizeList() {
		Map<String, ScreenSize> devices = new HashMap<String, ScreenSize>();

		devices.put("kindlepw2018", new ScreenSize(1072, 1448));
		devices.put("kindle2019", new ScreenSize(600, 800));

		return devices;
	}

	public String getDeviceFullName(String deviceId) {
		switch (deviceId) {
		case "kindlepw2018": {
			return "Kindle PW 2018";
		}
		case "kindle2019": {
			return "Kindle 2019";
		}
		}

		return null;
	}

	public String generateUuidFileName(String fileName) {
		final String uniqueId = UUID.randomUUID().toString();		
		final String extension = FilenameUtils.getExtension(fileName);

		final String newFileName = String.format("%s.%s", uniqueId, extension);

		return newFileName;
	}

	public String getFilenameForDownload(String originalFileName, String deviceName) {
		final String nameNoExt = FilenameUtils.removeExtension(originalFileName);
		final String extension = FilenameUtils.getExtension(originalFileName);
		final String toAppend = "(" + deviceName + ")";

		String downloadFileName = String.format("%s %s.%s", nameNoExt, toAppend, extension);
		
		// check if adding device name to the file name would make it longer
		// than the OS max file name
		// 255 chars is the baseline max file length for most OS's
		if(downloadFileName.length() > 255)
			downloadFileName = originalFileName;
		
		return downloadFileName;
	}
}
