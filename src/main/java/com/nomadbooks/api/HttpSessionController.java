package com.nomadbooks.api;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;

import javax.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.GetMapping;

import com.nomadbooks.config.HttpSessionConfig;

@Controller
public class HttpSessionController {
	private final HttpSessionConfig sessionConfig;

	@Autowired
	public HttpSessionController(HttpSessionConfig sessionConfig) {
		this.sessionConfig = sessionConfig;
	}

	@GetMapping("/sessions")
	public String getActiveSessionsData(ModelMap modelMap) {
		final List<HttpSession> sessionsList = sessionConfig.getActiveSessions();
		final List<String> result = new ArrayList<String>(sessionsList.size());

		String sessionData = null;
		for (int i = 0; i < sessionsList.size(); i++) {
			LocalDateTime creationTime = LocalDateTime
					.ofInstant(Instant.ofEpochMilli(sessionsList.get(i).getCreationTime()), ZoneId.systemDefault());

			Duration duration = Duration.between(creationTime, LocalDateTime.now());

			sessionData = String.format("Session created: %s, minutes elpased: %s", creationTime.toString(),
					duration.toMinutes());
			
			result.add(sessionData);
		}
		
		modelMap.addAttribute("sessionData", result);
		
		return "sessions";
	}

}
