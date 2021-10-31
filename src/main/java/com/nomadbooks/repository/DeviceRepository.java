package com.nomadbooks.repository;

import java.util.Optional;

import org.springframework.data.repository.CrudRepository;

import com.nomadbooks.model.Device;

public interface DeviceRepository extends CrudRepository<Device, Integer> {
	public Optional<Device> findById(Integer id);
}