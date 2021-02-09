package com.nomadbooks.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.context.annotation.ScopedProxyMode;
import org.springframework.stereotype.Service;

import com.nomadbooks.model.ScreenSize;
import com.nomadbooks.utils.Utils;

@Service
public class DeviceInfoService {
	private final Utils utils;

	@Autowired
	public DeviceInfoService(Utils utils) {
		this.utils = utils;
	}

	public String produceCustomDeviceName(float width, float height, String units) {
		String result = "custom";
		
		switch (units) {
			case "px": {
				result = String.format("%.0fx%.0f", width, height);
			}
		}
		
		return result;
	}

	public ScreenSize getScreenSizeForDevice(String device) {
		return utils.getDeviceScreenSizeList().get(device);
	}

}
