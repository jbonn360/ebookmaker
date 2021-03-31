package com.nomadbooks.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.nomadbooks.model.FeedbackSpamFilter;
import com.nomadbooks.model.FeedbackSubmission;
import com.nomadbooks.repository.FeedbackRepository;

@Service
public class FeedbackService {
	private final FeedbackRepository feedbackRepo;
	private final FeedbackSpamFilter spamFilter;
	
	@Autowired
	public FeedbackService(FeedbackRepository feedbackRepo, FeedbackSpamFilter spamFilter) {
		this.feedbackRepo = feedbackRepo;
		this.spamFilter = spamFilter;
	}
	
	public boolean processFeedback(final FeedbackSubmission feedback, final String ipAddress) {
		// validate not spam (limit submissions per hour by ip)
		if(!spamFilter.isSpam(ipAddress)) {
			// save in database
			feedbackRepo.save(feedback);			
			
			// send email - include sender email address in body so it's easy to reply to
			
			// log successful submission entry in spam filter
			spamFilter.logFeedbackSubmission(ipAddress);
			
			return true;
		}
		else
			return false;
	}
}
