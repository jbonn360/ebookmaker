package com.nomadbooks.repository;

import org.springframework.data.repository.CrudRepository;

import com.nomadbooks.model.StandardDevice;

public interface CustomDeviceRepository extends CrudRepository<StandardDevice, Integer> {
	
}
