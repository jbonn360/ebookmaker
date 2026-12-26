package com.ebookmaker.repository;

import java.util.Optional;

import org.springframework.data.repository.CrudRepository;

import com.ebookmaker.model.CustomDevice;

public interface CustomDeviceRepository extends CrudRepository<CustomDevice, Integer> {
	public Optional<CustomDevice> findByWidthAndHeight(final short width, final short height);
}
