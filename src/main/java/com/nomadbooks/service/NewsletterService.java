package com.nomadbooks.service;

import java.io.IOException;

import javax.validation.constraints.NotBlank;

import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.nomadbooks.utils.MailchimpAPIConst;

import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

@Service
public class NewsletterService {
	@Value("${app.mailchimp.api.key}")
	private String MAILCHIMP_API_KEY;

	@Value("${app.mailchimp.api.subscribe-url}")
	private String MAILCHIMP_API_SUBSCRIBE_URL;

	private final OkHttpClient httpClient;

	@Autowired
	public NewsletterService() {
		httpClient = new OkHttpClient();
	}

	public boolean subscribeUser(@NotBlank String email) {
		final JSONObject userData = new JSONObject();
		userData.put("email_address", email);
		userData.put("status", MailchimpAPIConst.ADD_CONTACT_STATUS_SUBSCRIBED);

		final RequestBody requestBody = RequestBody.create(
				MediaType.parse("application/json"), userData.toString());

		final Request request = new Request.Builder().url(MAILCHIMP_API_SUBSCRIBE_URL)
				.addHeader("Authorization", "Basic " + MAILCHIMP_API_KEY).post(requestBody).build();

		boolean result = false;

		try (Response response = httpClient.newCall(request).execute()) {

			if (!response.isSuccessful())
				throw new IOException("Unexpected code " + response);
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
