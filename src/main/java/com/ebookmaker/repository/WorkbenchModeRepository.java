package com.ebookmaker.repository;

import org.springframework.data.repository.CrudRepository;

import com.ebookmaker.model.WorkbenchMode;

public interface WorkbenchModeRepository extends CrudRepository<WorkbenchMode, Integer>{
	public WorkbenchMode findByNameIgnoreCase(final String name);
}
