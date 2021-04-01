package com.nomadbooks.model;

import java.time.Duration;
import java.time.Instant;
import java.util.Enumeration;
import java.util.Hashtable;

import javax.validation.constraints.NotBlank;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class FeedbackSpamFilter {
	private final Hashtable<String, FeedbackSpamFilterData> ipData;

	@Value("${app.feedback-spam-filter.reset.mins}")
	private Integer FILTER_RESET_PERIOD_MINS;

	@Value("${app.feedback-spam-filter.submissions-per-reset}")
	private Integer SUBMISSIONS_ALLOWED;

	public FeedbackSpamFilter() {
		ipData = new Hashtable<String, FeedbackSpamFilterData>();
	}

	public void logFeedbackSubmission(@NotBlank String ip) {
		clearOldEntries();

		if (ipData.containsKey(ip))
			ipData.get(ip).addSubmissionCount();
		else
			ipData.put(ip, new FeedbackSpamFilterData(Instant.now()));
	}

	public boolean isSpam(@NotBlank String ip) {
		if (ipData.containsKey(ip)) {
			final FeedbackSpamFilterData data = ipData.get(ip);

			// if allotted time period still has not passed
			if (data.getFirstSubmissionTime().plus(Duration.ofMinutes(FILTER_RESET_PERIOD_MINS)).isAfter(Instant.now()))
				if (data.getSubmissionsCount() >= SUBMISSIONS_ALLOWED)
					return true;
		}

		return false;
	}

	public void clearOldEntries() {
		Enumeration<String> keys = ipData.keys();

		while (keys.hasMoreElements()) {
			String key = keys.nextElement();
			if (ipData.get(key).getFirstSubmissionTime().plus(Duration.ofMinutes(FILTER_RESET_PERIOD_MINS))
					.isBefore(Instant.now()))
				ipData.remove(key);
		}
	}

}
