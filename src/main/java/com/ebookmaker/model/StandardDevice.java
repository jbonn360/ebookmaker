package com.ebookmaker.model;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;

@Entity(name = "device_standard")
public class StandardDevice extends Device {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;
	
	@NotBlank
	private String name;

	@Min(1)
	private short width;

	@Min(1)
	private short height;

	@Min(1)
	private short ppi;

	@Min(1950)
	private short year;
	
	@ManyToOne
	@JoinColumn(name = "model_id", nullable = false)
	private DeviceModel model;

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

	public short getPpi() {
		return ppi;
	}

	public short getYear() {
		return year;
	}
	
	public String getModelName() {
		return model.getName();
	}
}
