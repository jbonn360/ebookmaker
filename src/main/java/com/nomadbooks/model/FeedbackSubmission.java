package com.nomadbooks.model;

import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;

import org.hibernate.validator.constraints.Length;

public class FeedbackSubmission {
	
	@Email
	private String emailAddress;
	
	@NotBlank
	@Length(min = 1, max = 500)
	private String message;

	public FeedbackSubmission(String emailAddress, String message) {
		super();
		this.emailAddress = emailAddress;
		this.message = message;
	}

	public String getEmailAddress() {
		return emailAddress;
	}

	public String getMessage() {
		return message;
	}
}
