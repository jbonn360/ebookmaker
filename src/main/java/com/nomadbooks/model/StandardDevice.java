package com.nomadbooks.model;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;

@Entity
public class StandardDevice extends Device{
	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	public Integer id;
	
	@NotBlank
	public String name;

	@Min(1)
	public short width;

	@Min(1)
	public short height;

	@Min(1)
	public short ppi;

	@Min(1950)
	public short year;

}
