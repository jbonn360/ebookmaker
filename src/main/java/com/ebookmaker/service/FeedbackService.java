package com.ebookmaker.service;

import java.time.format.DateTimeFormatter;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.stereotype.Service;

import com.ebookmaker.model.FeedbackSpamFilter;
import com.ebookmaker.model.FeedbackSubmission;
import com.ebookmaker.repository.FeedbackRepository;

@Service
public class FeedbackService {
	private final EmailService emailService;
	private final FeedbackRepository feedbackRepo;
	private final FeedbackSpamFilter spamFilter;
	
	@Value("${app.feedback.allow-submissions}")
	private boolean ALLOW_SUBMISSIONS;

	@Value("${app.feedback.notification-recipient}")
	private String EMAIL_NOTIFICATION_RECIPIENT;

	@Value("${app.feedback.notification-sender}")
	private String EMAIL_NOTIFICATION_SENDER;

	@Autowired
	public FeedbackService(final FeedbackRepository feedbackRepo, final EmailService emailService, final FeedbackSpamFilter spamFilter) {
		this.emailService = emailService;
		this.feedbackRepo = feedbackRepo;
		this.spamFilter = spamFilter;
	}

	public boolean processFeedback(final FeedbackSubmission feedback, final String ipAddress) {
		if(!ALLOW_SUBMISSIONS)
			return false;
		
		// validate not spam (limit submissions per hour by ip)
		if (!spamFilter.isSpam(ipAddress)) {
			// save in database
			feedbackRepo.save(feedback);

			// send email			
			final var subject = String.format("[Feedback] New Message by %s", feedback.getEmailAddress());
			final var submissionDTString = feedback.getDateTimeSubmitted().toLocalDateTime()
					.format(DateTimeFormatter.ofPattern("EEE, dd MMMM yyyy HH:mm"));			
			final var body = String.format("%s left the following message on %s:\n\n%s", feedback.getEmailAddress(),
					submissionDTString, feedback.getMessage());
			
			try {
				emailService.sendSimpleMessage(EMAIL_NOTIFICATION_RECIPIENT, subject, body, EMAIL_NOTIFICATION_SENDER);
			} catch(MailException e) {
				System.out.println("Error occurred: " + e.getMessage());
				return false;
			}
			
			// log successful submission entry in spam filter
			spamFilter.logFeedbackSubmission(ipAddress);

			return true;
		} else
			return false;
	}
}
