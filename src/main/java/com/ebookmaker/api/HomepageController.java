package com.ebookmaker.api;

import java.io.IOException;
import java.sql.Timestamp;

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

import com.ebookmaker.model.Device;
import com.ebookmaker.model.PdfDocument;
import com.ebookmaker.service.AnalyticsService;
import com.ebookmaker.service.DeviceInfoService;
import com.ebookmaker.service.DocumentProcessingService;
import com.ebookmaker.utils.SessionParams;

//@RestController
@Controller
public class HomepageController {
	private final DocumentProcessingService documentService;
	private final DeviceInfoService deviceService;
	private final AnalyticsService analyticsService;

	@Autowired
	public HomepageController(DocumentProcessingService documentService, DeviceInfoService deviceService,
			AnalyticsService analyticsService) {
		this.documentService = documentService;
		this.deviceService = deviceService;
		this.analyticsService = analyticsService;
	}

	@GetMapping("/")
	public String loadHomePage(HttpSession session, ModelMap modelMap) throws IOException {
		analyticsService.getOrCreateSessionIdIfNotExist(session);

		modelMap.addAttribute("deviceMap", deviceService.getAllStandardDeviceIdNamesMap());
		modelMap.addAttribute("deviceMapDefaultId", deviceService.getMostPopularDeviceId());

		return "home";
	}

	@ResponseBody
	@PostMapping("/upload")
	public ResponseEntity<Object> handleFileUpload(@RequestParam("file") MultipartFile file, int deviceId, short width,
			short height, HttpServletRequest request) throws IOException {
		// String deviceInfo = null;

		final Device device = deviceService.getOrConstructDevice(deviceId, width, height);

		// if (device.equals("custom")) {
		// deviceInfo = deviceService.produceCustomDeviceName(width, height, "px"); //
		// todo: get unit from UI
		// } else {
		// check for invalid device name
		if (device.getName() == null)
			return ResponseEntity.badRequest().build();

		// deviceInfo = device;

		// final ScreenSize deviceSize = deviceService.getScreenSizeForDevice(device);
		// width = deviceSize.getWidth();
		// height = deviceSize.getHeight();
		// }

		documentService.loadDocument(file.getBytes());
		final PdfDocument pdfDocument = new PdfDocument(file.getBytes(), file.getOriginalFilename(), file.getSize(),
				documentService.getDocument().getNumberOfPages());

		// saving session data
		request.getSession().setAttribute(SessionParams.PDF_DOCUMENT, pdfDocument);
		request.getSession().setAttribute(SessionParams.DEVICE, device);
		request.getSession().setAttribute(SessionParams.IS_NEW_BOOK, true);

		// PdfDocument document = storageService.load();
		final int sessionId = analyticsService.getOrCreateSessionIdIfNotExist(request.getSession());

		analyticsService.logUploadSessionData(sessionId, new Timestamp(System.currentTimeMillis()),
				documentService.getDocument().getNumberOfPages(), file.getSize(), device, request.getSession());

		// redirecting to workbench
		final String workbenchUrl = String.format("/workbench?width=%d&height=%d", device.getWidth(),
				device.getHeight());

		final JSONObject json = new JSONObject();
		json.put("callback", workbenchUrl);

		return new ResponseEntity<Object>(json.toString(), HttpStatus.CREATED);
	}
}
