package com.nomadbooks.utils;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Base64;
import java.util.Dictionary;
import java.util.HashMap;
import java.util.Map;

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
}
