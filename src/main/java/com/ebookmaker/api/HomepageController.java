package com.ebookmaker.api;

import java.io.IOException;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.multipart.MultipartFile;

import com.ebookmaker.service.AnalyticsService;
import com.ebookmaker.service.DeviceInfoService;
import com.ebookmaker.service.DocumentUploadService;

//@RestController
@Controller
public class HomepageController {
	private final DeviceInfoService deviceService;
	private final AnalyticsService analyticsService;
	private final DocumentUploadService uploadService;

	@Autowired
	public HomepageController(final DeviceInfoService deviceService,
			final AnalyticsService analyticsService, final DocumentUploadService uploadService) {
		this.deviceService = deviceService;
		this.analyticsService = analyticsService;
		this.uploadService = uploadService;
	}

	@GetMapping("/")
	public String loadHomePage(final HttpSession session, final ModelMap modelMap) throws IOException {
		analyticsService.getOrCreateSessionIdIfNotExist(session);

		modelMap.addAttribute("deviceMap", deviceService.getAllStandardDeviceIdNamesMap());
		modelMap.addAttribute("deviceMapDefaultId", deviceService.getMostPopularDeviceId());

		return "home";
	}

	@ResponseBody
	@PostMapping("/upload")
	public ResponseEntity<Object> handleFileUpload(final @RequestParam("file") MultipartFile file, final int deviceId, final short width,
			final short height, final HttpServletRequest request) throws IOException {
		final var device = deviceService.getOrConstructDevice(deviceId, width, height);
		if (device.getName() == null) {
			return ResponseEntity.badRequest().build();
		}
		uploadService.prepareUpload(file, device, request);

		// redirecting to workbench
		final var workbenchUrl = String.format("/workbench?width=%d&height=%d", device.getWidth(),
				device.getHeight());

		final var json = new JSONObject();
		json.put("callback", workbenchUrl);

		return new ResponseEntity<Object>(json.toString(), HttpStatus.CREATED);
	}
}
