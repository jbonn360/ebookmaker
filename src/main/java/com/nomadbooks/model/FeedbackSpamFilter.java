package com.nomadbooks.model;

import java.time.Duration;
import java.time.Instant;
import java.util.Enumeration;
import java.util.Hashtable;

import javax.validation.constraints.NotBlank;

import org.springframework.stereotype.Component;

@Component
public class FeedbackSpamFilter {
	private final Hashtable<String, FeedbackSpamFilterData> ipData;
	private final Duration threshold = Duration.ofHours(1);
	private final int submissionsAllowed = 2;
	
	public FeedbackSpamFilter() {
		ipData = new Hashtable<String, FeedbackSpamFilterData>();
	}
	
	public void logFeedbackSubmission(@NotBlank String ip) {
		clearOldEntries();
		
		if(ipData.containsKey(ip)) 
			ipData.get(ip).addSubmissionCount();
		else 
			ipData.put(ip, new FeedbackSpamFilterData(Instant.now()));		
	}
	
	public boolean isSpam(@NotBlank String ip) {	
		if(ipData.containsKey(ip)) {
			final FeedbackSpamFilterData data = ipData.get(ip);
			
			// if allotted time period still has not passed
			if(data.getFirstSubmissionTime().plus(threshold).isAfter(Instant.now()))
				if(data.getSubmissionsCount() >= submissionsAllowed)
					return true;
		}
		
		return false;	
	}
	
	public void clearOldEntries() {
		Enumeration<String> keys = ipData.keys();
		
		while(keys.hasMoreElements()) {			 
            String key = keys.nextElement();
            if(ipData.get(key).getFirstSubmissionTime().plus(threshold).isBefore(Instant.now()))
            	ipData.remove(key);            
        }
	}
	
}
