package com.ebookmaker.model;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;

@Entity
public class WorkbenchMode {
	@Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
	
	private String name;
	
	public static String OVERLAID = "overlaid";
	public static String PAGE_BY_PAGE = "page-by-page";
	
	public boolean isThis(final String mode) {
		return name.toLowerCase().equals(mode.toLowerCase());
	}
}
