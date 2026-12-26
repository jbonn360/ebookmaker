package com.ebookmaker.model;

import java.sql.Timestamp;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

@Entity
public class FeedbackSubmission {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;

	@NotBlank
	@Email
	@Size(max = 100)
	private String emailAddress;

	@NotBlank
	@Size(min = 1, max = 500)
	private String message;

	@NotNull
	private Timestamp dateTimeSubmitted;

	public FeedbackSubmission(final String emailAddress, final String message, final Timestamp dateTimeSubmitted) {
		super();
		this.emailAddress = emailAddress;
		this.message = message;
		this.dateTimeSubmitted = dateTimeSubmitted;
	}

	public String getEmailAddress() {
		return emailAddress;
	}

	public String getMessage() {
		return message;
	}

	public Timestamp getDateTimeSubmitted() {
		return dateTimeSubmitted;
	}
}
