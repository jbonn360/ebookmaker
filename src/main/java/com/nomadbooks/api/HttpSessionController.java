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

import org.openjdk.jol.info.ClassLayout;

@Controller
public class HttpSessionController {
	private final HttpSessionConfig sessionConfig;

	@Autowired
	public HttpSessionController(HttpSessionConfig sessionConfig) {
		this.sessionConfig = sessionConfig;
	}

	//@GetMapping("/sessions")
	public String getActiveSessionsData(ModelMap modelMap) {
		final List<HttpSession> sessionsList = sessionConfig.getActiveSessions();
		final List<String> result = new ArrayList<String>(sessionsList.size());

		String sessionData = null;
		for (int i = 0; i < sessionsList.size(); i++) {
			LocalDateTime creationTime = LocalDateTime
					.ofInstant(Instant.ofEpochMilli(sessionsList.get(i).getCreationTime()), ZoneId.systemDefault());

			Duration duration = Duration.between(creationTime, LocalDateTime.now());
			
			long memoryUsed = ClassLayout.parseInstance(sessionsList.get(i)).instanceSize();

			sessionData = String.format("Created on: %s, duration: %smin(s), memory used: %db", creationTime.toString(),
					duration.toMinutes(), memoryUsed);

			result.add(sessionData);
		}
		
		modelMap.addAttribute("sessionData", result);
		
		return "sessions";
	}

}
