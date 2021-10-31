package com.nomadbooks.service;

import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Service;

import com.nomadbooks.model.Device;
import com.nomadbooks.model.ScreenSize;
import com.nomadbooks.repository.DeviceRepository;
import com.nomadbooks.utils.Utils;

@Service
public class DeviceInfoService {

	private final DeviceRepository deviceRepo;
	private final Utils utils;

	@Autowired
	public DeviceInfoService(DeviceRepository deviceRepo, Utils utils) {
		this.deviceRepo = deviceRepo;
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

	public Map<Integer, String> getAllDeviceIdNamesMap() {
		final Map<Integer, String> result = new HashMap<Integer, String>();

		deviceRepo.findAll().forEach(device -> result.put(device.getId(), device.getName()));

		return result;
	}

	public Device getDeviceById(int deviceId, short width, short height) {
		if(deviceId < 0)
			return new Device(width, height);
		else
			return deviceRepo.findById(deviceId).get();
	}

}
