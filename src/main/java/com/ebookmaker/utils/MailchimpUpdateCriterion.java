package com.ebookmaker.utils;

import javax.validation.constraints.NotEmpty;

public class MailchimpUpdateCriterion {
	public static final String ALL = "All Updates";
	public static final String MAJOR = "Major Updates";

	public static String parse(final @NotEmpty String criterionStr) {
		switch (criterionStr) {
			case "major": 
				return MAJOR;			
			case "all":
				return ALL;			
			default: 
				return ALL;			
		}
	}
}
