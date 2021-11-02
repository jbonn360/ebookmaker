package com.nomadbooks.model;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;

public class StandardDevice implements Device{
	@NotBlank
	private String name;
	
	@Min(1)
	private short ppi;

	@Min(1950)
	private short year;

}
