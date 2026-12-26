package com.ebookmaker.api;

import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.GetMapping;

import com.ebookmaker.service.SessionInspectionService;

@Controller
public class HttpSessionController {
    private final SessionInspectionService sessionService;

    public HttpSessionController(final SessionInspectionService sessionService) {
        this.sessionService = sessionService;
    }

    @GetMapping("/sessions")
    public String getActiveSessionsData(final ModelMap modelMap) {
        modelMap.addAttribute("sessionData", sessionService.getActiveSessionDescriptions());
        return "sessions";
    }
}
