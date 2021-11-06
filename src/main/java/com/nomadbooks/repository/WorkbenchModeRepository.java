package com.nomadbooks.repository;

import org.springframework.data.repository.CrudRepository;

import com.nomadbooks.model.WorkbenchMode;

public interface WorkbenchModeRepository extends CrudRepository<WorkbenchMode, Integer>{
	public WorkbenchMode findByNameIgnoreCase(String name);
}
