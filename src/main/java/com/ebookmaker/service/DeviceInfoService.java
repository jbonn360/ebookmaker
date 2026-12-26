package com.ebookmaker.service;

import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ebookmaker.model.CustomDevice;
import com.ebookmaker.model.Device;
import com.ebookmaker.model.StandardDevice;
import com.ebookmaker.repository.CustomDeviceRepository;
import com.ebookmaker.repository.SessionDataRepository;
import com.ebookmaker.repository.StandardDeviceRepository;

/**
 * @author darrow
 *
 */
@Service
public class DeviceInfoService {

	private final StandardDeviceRepository standardDeviceRepo;
	private final CustomDeviceRepository customDeviceRepo;
	private final SessionDataRepository sessionDataRepo;

	@Autowired
	public DeviceInfoService(final StandardDeviceRepository deviceRepo, final CustomDeviceRepository customDeviceRepo,
			final SessionDataRepository sessionDataRepo) {
		this.standardDeviceRepo = deviceRepo;
		this.customDeviceRepo = customDeviceRepo;
		this.sessionDataRepo = sessionDataRepo;
	}

	public Map<Integer, String> getAllStandardDeviceIdNamesMap() {
		final List<StandardDevice> deviceList = StreamSupport.stream(standardDeviceRepo.findAll().spliterator(), false)
				.collect(Collectors.toList());

		Collections.sort(deviceList, new Comparator<StandardDevice>() {
			@Override
			public int compare(final StandardDevice device1, final StandardDevice device2) {
				final var modelNameCompare = device1.getModelName().compareToIgnoreCase(device2.getModelName());

				if (modelNameCompare != 0)
					return modelNameCompare;
				else {
					final var releaseYearCompare = Integer.compare(device1.getYear(), device2.getYear());

					if (releaseYearCompare != 0)
						return releaseYearCompare;
					else
						return device1.getName().compareTo(device2.getName());
				}
			}
		});
		
		Collections.reverse(deviceList);

		final Map<Integer, String> result = new LinkedHashMap<Integer, String>();
		deviceList.forEach(device -> result.put(device.getId(), device.getName()));

		return result;
	}

	/**
	 * @param deviceId id of the device, or -1 if custom
	 * @param width    only relevant if constructing custom device
	 * @param height   only relevant if constructing custom device
	 * @return
	 */
	public Device getOrConstructDevice(final int deviceId, final short width, final short height) {
		if (deviceId < 0)
			return new CustomDevice(width, height);
		else
			return standardDeviceRepo.findById(deviceId).get();
	}

	public Device persistOrLoadCustomDeviceInstance(final CustomDevice device) {
		final var result = customDeviceRepo.findByWidthAndHeight(device.getWidth(),
				device.getHeight());

		if (result.isEmpty())
			return customDeviceRepo.save(device);
		else
			return result.get();
	}

	public int getMostPopularDeviceId() {
		final var mostPopularDevice = sessionDataRepo.findMostPopularStandardDeviceId();
		
		if(mostPopularDevice.isPresent())
			return mostPopularDevice.get();
		else
			return standardDeviceRepo.findTopByOrderByYearDesc().getId();
	}

}
