package com.nomadbooks.model;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;

/**
 * @author darrow
 *
 */
@Entity
public class Device {
	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Integer id;

	@NotBlank
	private String name;

	@Min(1)
	private short width;

	@Min(1)
	private short height;

	@Min(1)
	private short ppi;

	private boolean customDevice;

	public short getWidth() {
		return width;
	}

	public short getHeight() {
		return height;
	}

	public short getPpi() {
		return ppi;
	}

	public short getYear() {
		return year;
	}

	@Min(1950)
	private short year;

	public Integer getId() {
		return id;
	}

	public String getName() {
		return name;
	}

	public boolean isCustomDevice() {
		return customDevice;
	}

	public Device() {

	}

	
	//
	/** Creates an instance for a custom device
	 * @param width
	 * @param height
	 */
	public Device(@Min(1) short width, @Min(1) short height) {
		this.name = String.format("%dx%d", width, height);
		this.width = width;
		this.height = height;
		this.customDevice = true;
	}

}
