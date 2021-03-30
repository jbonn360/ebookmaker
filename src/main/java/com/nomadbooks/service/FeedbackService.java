package com.nomadbooks.service;

import org.springframework.stereotype.Service;

import com.nomadbooks.model.FeedbackSubmission;

@Service
public class FeedbackService {
	public FeedbackService() {
		
	}
	
	public void processFeedback(final FeedbackSubmission feedback) {
		// validate not spam (limit submissions per hour by ip)
		// save in database
		// send email - include sender email address in body so it's easy to reply to
	}
}
