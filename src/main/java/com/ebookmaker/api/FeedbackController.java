package com.ebookmaker.api;

import java.sql.Timestamp;

import javax.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import com.ebookmaker.model.FeedbackSubmission;
import com.ebookmaker.service.FeedbackService;
import com.ebookmaker.utils.Utils;

@Controller
public class FeedbackController {
	private final FeedbackService feedbackService;
	private final Utils utils;

	@Autowired
	public FeedbackController(final FeedbackService feedbackService, final Utils utils) {
		this.feedbackService = feedbackService;
		this.utils = utils;
	}

	@PostMapping(path = "/feedback")
	@ResponseBody
	public boolean submitFeedback(final @RequestParam("email") String email, final @RequestParam("message") String message,
			final HttpServletRequest request) {
		final var ipAddress = utils.getClientIp(request);
		
		if(!ipAddress.isEmpty()) {
			final var now = new Timestamp(System.currentTimeMillis());
			return feedbackService.processFeedback(new FeedbackSubmission(email, message, now), ipAddress);			
		}
		else
			return false;
	}
}
