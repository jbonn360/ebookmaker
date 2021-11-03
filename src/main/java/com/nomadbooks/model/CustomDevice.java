package com.nomadbooks.model;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;

@Entity
public class CustomDevice extends Device {
	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	public Integer id;
	
	@NotBlank
	private String name;	
	
	@Min(1)
	public short width;

	@Min(1)
	public short height;
	
	public CustomDevice(@Min(1) short width, @Min(1) short height) {
		this.name = String.format("%dx%d", width, height);
		this.width = width;
		this.height = height;
	}
}
