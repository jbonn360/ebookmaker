package com.nomadbooks.service;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.nomadbooks.model.CustomDevice;
import com.nomadbooks.model.Device;
import com.nomadbooks.repository.CustomDeviceRepository;
import com.nomadbooks.repository.StandardDeviceRepository;

/**
 * @author darrow
 *
 */
@Service
public class DeviceInfoService {

	private final StandardDeviceRepository standardDeviceRepo;
	private final CustomDeviceRepository customDeviceRepo;

	@Autowired
	public DeviceInfoService(StandardDeviceRepository deviceRepo, CustomDeviceRepository customDeviceRepo) {
		this.standardDeviceRepo = deviceRepo;
		this.customDeviceRepo = customDeviceRepo;
	}

	public Map<Integer, String> getAllStandardDeviceIdNamesMap() {
		final Map<Integer, String> result = new HashMap<Integer, String>();

		standardDeviceRepo.findAll().forEach(device -> result.put(device.getId(), device.getName()));

		return result;
	}

	/**
	 * @param deviceId id of the device, or -1 if custom
	 * @param width    only relevant if constructing custom device
	 * @param height   only relevant if constructing custom device
	 * @return
	 */
	public Device getOrConstructDevice(int deviceId, short width, short height) {
		if (deviceId < 0)
			return new CustomDevice(width, height);
		else
			return standardDeviceRepo.findById(deviceId).get();
	}

	public Device persistOrLoadCustomDeviceInstance(final CustomDevice device) {
		final Optional<CustomDevice> result = customDeviceRepo.findByWidthAndHeight(device.getWidth(),
				device.getHeight());

		if (result.isEmpty())
			return customDeviceRepo.save(device);
		else
			return result.get();
	}

}
