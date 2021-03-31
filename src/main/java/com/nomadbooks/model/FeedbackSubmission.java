package com.nomadbooks.model;

import java.sql.Timestamp;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

import org.hibernate.validator.constraints.Length;

@Entity
public class FeedbackSubmission {
	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Integer id;
	
	@NotBlank
	@Email
	private String emailAddress;
	
	@NotBlank
	@Length(min = 1, max = 500)
	private String message;
	
	@NotNull
	private Timestamp dateTimeSubmitted; 

	public FeedbackSubmission(String emailAddress, String message, Timestamp dateTimeSubmitted) {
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
