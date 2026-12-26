package com.ebookmaker.api;

import javax.validation.constraints.Email;
import javax.validation.constraints.NotEmpty;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import com.ebookmaker.service.NewsletterService;

@Controller
public class NewsletterController {
	private final NewsletterService newsletterService;

	@Autowired
	public NewsletterController(final NewsletterService newsletterService) {
		this.newsletterService = newsletterService;
	}

	@ResponseBody
	@PostMapping(path = "/subscribe")
	public boolean subscribe(final @NotEmpty @Email String email, final @NotEmpty String updateCriterion) {
		return newsletterService.subscribeUser(email, updateCriterion);
	}
	
	@GetMapping(path = "/Welcome")
	public String loadWelcomePage() {
		return "welcome";
	}
}
