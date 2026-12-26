package com.ebookmaker.service;

import java.io.IOException;
import java.security.NoSuchAlgorithmException;

import javax.validation.constraints.Email;
import javax.validation.constraints.NotEmpty;

import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.ebookmaker.utils.MailchimpUpdateCriterion;
import com.ebookmaker.utils.MailchimpAPIConst;
import com.ebookmaker.utils.Utils;

import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;

@Service
public class NewsletterService {
	@Value("${app.newsletter.allow-subscriptions}")
	private boolean ALLOW_SUBSCRIPTIONS;
	
	@Value("${app.mailchimp.api.key}")
	private String MAILCHIMP_API_KEY;

	@Value("${app.mailchimp.api.subscribe-url}")
	private String MAILCHIMP_API_SUBSCRIBE_URL;

	private final OkHttpClient httpClient;
	
	private final Utils utils;

	@Autowired
	public NewsletterService(final Utils utils) {
		httpClient = new OkHttpClient();
		this.utils = utils;
	}

	public boolean subscribeUser(final @NotEmpty @Email String email, final @NotEmpty String updateCriterion) {
		if(!ALLOW_SUBSCRIPTIONS)
			return false;
		
		final var userData = new JSONObject();
		userData.put("email_address", email);
		//userData.put("status_if_new", MailchimpAPIConst.ADD_CONTACT_STATUS_SUBSCRIBED);
		userData.put("status_if_new", MailchimpAPIConst.ADD_CONTACT_STATUS_PENDING);
		
		final var mergeFieldsData = new JSONObject();
		// UPDTCRITON = custom user field name in MailChimp
		mergeFieldsData.put("UPDTCRITON", MailchimpUpdateCriterion.parse(updateCriterion));		
		userData.put("merge_fields", mergeFieldsData);		
		
		
		String emailHash = null;
		try { emailHash = utils.getMD5Hash(email); }
		catch (NoSuchAlgorithmException e) { System.out.println("Error occurred: " + e.getMessage()); }
		
		/* emailHash += "a"; */
		
		final var subscribeUrlWithEmailHash = MAILCHIMP_API_SUBSCRIBE_URL.concat("/").concat(emailHash);

		final var requestBody = RequestBody.create(
				MediaType.parse("application/json"), userData.toString());

		final var request = new Request.Builder().url(subscribeUrlWithEmailHash)
				.addHeader("Authorization", "Basic " + MAILCHIMP_API_KEY).put(requestBody).build();

		boolean result = false;

		try (final var response = httpClient.newCall(request).execute()) {

			if (!response.isSuccessful())
				throw new IOException("Unexpected code " + response.body().string());
			else
				result = true;

			// Get response body
			//System.out.println(response.body().string());
		} catch (IOException e) {
			System.out.println("Error occurred: " + e.getMessage());
		}

		return result;
	}
}
