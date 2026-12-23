package com.ebookmaker.repository;

import java.util.Optional;

import org.springframework.data.repository.CrudRepository;

import com.ebookmaker.model.StandardDevice;

public interface StandardDeviceRepository extends CrudRepository<StandardDevice, Integer> {
	public Optional<StandardDevice> findById(Integer id);

	public StandardDevice findTopByOrderByYearDesc();
}