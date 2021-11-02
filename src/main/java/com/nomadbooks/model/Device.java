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
public interface Device {
	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	public Integer id;

	@Min(1)
	public short width;

	@Min(1)
	short height;

}
