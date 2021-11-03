package com.nomadbooks.model;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;

@Entity(name = "device_custom")
public class CustomDevice extends Device {
	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Integer id;
	
	@NotBlank
	private String name;	
	
	@Min(1)
	private short width;

	@Min(1)
	private short height;
	
	public Integer getId() {
		return id;
	}

	public String getName() {
		return name;
	}

	public short getWidth() {
		return width;
	}

	public short getHeight() {
		return height;
	}

	public CustomDevice(@Min(1) short width, @Min(1) short height) {
		this.name = String.format("%dx%d", width, height);
		this.width = width;
		this.height = height;
	}
}
