package com.nomadbooks.model;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.UniqueConstraint;
import javax.validation.constraints.NotBlank;

@Entity
public class Device {
	@Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Integer id;
	
	@NotBlank
	private String name;

	public Integer getId() {
		return id;
	}

	public String getName() {
		return name;
	}

	public Device(@NotBlank String name) {
		this.name = name;
	}
	
	public Device() {
		
	}
}
