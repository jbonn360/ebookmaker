package com.nomadbooks.service;

import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.nomadbooks.model.CustomDevice;
import com.nomadbooks.model.Device;
import com.nomadbooks.repository.StandardDeviceRepository;

/**
 * @author darrow
 *
 */
/**
 * @author darrow
 *
 */
/**
 * @author darrow
 *
 */
@Service
public class DeviceInfoService {

	private final StandardDeviceRepository standardDeviceRepo;
	//private final Utils utils;

	@Autowired
	public DeviceInfoService(StandardDeviceRepository deviceRepo/* , Utils utils */) {
		this.standardDeviceRepo = deviceRepo;
		//this.utils = utils;
	}

//	public ScreenSize getScreenSizeForDevice(String device) {
//		return utils.getDeviceScreenSizeList().get(device);
//	}

	public Map<Integer, String> getAllStandardDeviceIdNamesMap() {
		final Map<Integer, String> result = new HashMap<Integer, String>();

		standardDeviceRepo.findAll().forEach(device -> result.put(device.getId(), device.getName()));

		return result;
	}

		
	/**
	 * @param deviceId id of the device, or -1 if custom
	 * @param width only relevant if constructing custom device
	 * @param height only relevant if constructing custom device
	 * @return
	 */
	public Device getOrConstructDevice(int deviceId, short width, short height) {
		if(deviceId < 0)
			return new CustomDevice(width, height);
		else
			return standardDeviceRepo.findById(deviceId).get();
	}

}
