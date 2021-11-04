package com.nomadbooks.repository;

import java.util.Optional;

import org.springframework.data.repository.CrudRepository;

import com.nomadbooks.model.CustomDevice;

public interface CustomDeviceRepository extends CrudRepository<CustomDevice, Integer> {
	public Optional<CustomDevice> findByWidthAndHeight(short width, short height);
}
