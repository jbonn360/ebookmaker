package com.nomadbooks.repository;

import org.springframework.data.repository.CrudRepository;

import com.nomadbooks.model.Device;

public interface DeviceRepository extends CrudRepository<Device, Integer> {
	public Device findByName(String name);
}