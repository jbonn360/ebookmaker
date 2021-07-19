package com.nomadbooks.api;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AcknowledgementsController {
	
	@GetMapping("/Acknowledgements")
	public String loadAcknoledgementsPage() {
		return "acknowledgements";
	}
}
