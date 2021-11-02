package com.nomadbooks.model;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;

public class CustomDevice implements Device {
	@NotBlank
	private String name;	
	
	public CustomDevice(@Min(1) short width, @Min(1) short height) {
		this.name = String.format("%dx%d", width, height);
		this.width = width;
		this.height = height;
	}
}
