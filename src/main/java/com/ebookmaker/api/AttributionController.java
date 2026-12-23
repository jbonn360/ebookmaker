package com.ebookmaker.api;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AttributionController {
	
	@GetMapping("/attribution")
	public String loadAcknoledgementsPage() {
		return "attribution";
	}
}
