package com.ebookmaker.model;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.validation.constraints.Min;

@Entity(name = "device_custom")
public class CustomDevice extends Device {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;
	
	@Min(1)
	private short width;

	@Min(1)
	private short height;
	
	public Integer getId() {
		return id;
	}

	public short getWidth() {
		return width;
	}

	public short getHeight() {
		return height;
	}
	
	public String getName() {
		return String.format("%dx%d", width, height);
	}

	public CustomDevice(final @Min(1) short width, final @Min(1) short height) {
		this.width = width;
		this.height = height;
	}
	
	public CustomDevice() {		}
}
