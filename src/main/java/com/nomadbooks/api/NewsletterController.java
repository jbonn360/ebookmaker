package com.nomadbooks.api;

import java.io.IOException;

import javax.validation.constraints.NotEmpty;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

@Controller
public class NewsletterController {
	@Autowired
	public void NewsletterControllerController() {

	}

	@PostMapping(path="/subscribe")
	public String subscribeUser(@NotEmpty String email) {
		final String mailChimpServerPrefix = "us1";
		final String mailChimpAPI = "api.mailchimp.com/3.0/ping";
		final String mailChimpAPIKey = "beff7e33f79cef681027fd9d54367356-us1";
		
		final String apiUrl = String.format("https://%s.%s", mailChimpServerPrefix, mailChimpAPI);
		String result = "";
		
		final OkHttpClient httpClient = new OkHttpClient();
		 
		 Request request = new Request.Builder()
	                .url(apiUrl)
	                .addHeader("user", mailChimpAPIKey)
	                .build();

	        try (Response response = httpClient.newCall(request).execute()) {

	            if (!response.isSuccessful()) throw new IOException("Unexpected code " + response);

	            // Get response body
	            result = response.body().string();
	        } catch(IOException e) {
	        	System.out.println("Error occurred: " + e.getMessage());
	        }
		
		return result;
	}
}
