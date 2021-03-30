package com.nomadbooks.api;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.nomadbooks.model.FeedbackSubmission;
import com.nomadbooks.service.FeedbackService;

@Controller
public class FeedbackController {
	private final FeedbackService feedbackService;
	
	@Autowired
	public FeedbackController(FeedbackService feedbackService) {
		this.feedbackService = feedbackService;
	}

	@PostMapping(path = "/feedback")
	public boolean submitFeedback(@RequestParam("email") String email, @RequestParam("message") String message) {
		feedbackService.processFeedback(new FeedbackSubmission(email, message));
		
		return true;
	}
}
