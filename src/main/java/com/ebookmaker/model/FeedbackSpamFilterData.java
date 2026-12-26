package com.ebookmaker.model;

import java.time.Instant;

public class FeedbackSpamFilterData {
	private Instant firstSubmissionTime;
	private int submissionsCount;
	
	public Instant getFirstSubmissionTime() {
		return firstSubmissionTime;
	}

	public int getSubmissionsCount() {
		return submissionsCount;
	}

	public FeedbackSpamFilterData(final Instant firstSubmissionTime) {
		this.firstSubmissionTime = firstSubmissionTime;
		submissionsCount = 1;
	}
	
	public void addSubmissionCount() {
		submissionsCount++;
	}
}
