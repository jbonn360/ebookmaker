package com.nomadbooks.api;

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
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.multipart.MultipartFile;

import com.nomadbooks.exception.StorageFileNotFoundException;
import com.nomadbooks.model.Device;
import com.nomadbooks.model.PdfDocument;
import com.nomadbooks.model.ScreenSize;
import com.nomadbooks.service.AnalyticsService;
import com.nomadbooks.service.DeviceInfoService;
import com.nomadbooks.service.DocumentProcessingService;
import com.nomadbooks.utils.SessionParams;
import com.nomadbooks.utils.Utils;

//@RestController
@Controller
public class HomepageController {
	private final DocumentProcessingService documentService;
	private final DeviceInfoService deviceService;
	private final AnalyticsService analyticsService;
	private final Utils utils;

	@Autowired
	public HomepageController(DocumentProcessingService documentService, DeviceInfoService deviceService, Utils utils,
			AnalyticsService analyticsService) {
		this.documentService = documentService;
		this.deviceService = deviceService;
		this.utils = utils;

		this.analyticsService = analyticsService;
	}

	@GetMapping("/")
	public String loadHomePage(HttpSession session, ModelMap modelMap) throws IOException {
		analyticsService.getOrCreateSessionIdIfNotExist(session);

		modelMap.addAttribute("deviceMap", deviceService.getAllDeviceIdNamesMap());

		return "home";
	}

	@ResponseBody
	@PostMapping("/upload")
	public ResponseEntity<Object> handleFileUpload(@RequestParam("file") MultipartFile file, int deviceId, short width,
			short height, HttpServletRequest request) throws IOException {
		// String deviceInfo = null;

		final Device device = deviceService.getDeviceById(deviceId, width, height);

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
		request.getSession().setAttribute(SessionParams.PDF_DOCUMENT.value(), pdfDocument);
		request.getSession().setAttribute(SessionParams.DEVICE.value(), device);
		request.getSession().setAttribute(SessionParams.IS_NEW_BOOK.value(), true);

		// PdfDocument document = storageService.load();
		final int sessionId = analyticsService.getOrCreateSessionIdIfNotExist(request.getSession());

		analyticsService.addUploadSessionData(sessionId, new Timestamp(System.currentTimeMillis()),
				documentService.getDocument().getNumberOfPages(), file.getSize(), device);

		// redirecting to workbench
		final String workbenchUrl = String.format("/workbench?width=%.2f&height=%.2f", (float) device.getWidth(),
				(float) device.getHeight());

		final JSONObject json = new JSONObject();
		json.put("callback", workbenchUrl);

		return new ResponseEntity<Object>(json.toString(), HttpStatus.CREATED);
	}

	@ExceptionHandler(StorageFileNotFoundException.class)
	public ResponseEntity<?> handleStorageFileNotFound(StorageFileNotFoundException exc) {
		return ResponseEntity.notFound().build();
	}

//	@PostMapping("/remove")
//	public void removeUploadedFile(@RequestParam("fileName") String fileName) {
//		storageService.delete(fileName);
//	}

//	@GetMapping("/files/{filename:.+}")
//	@ResponseBody
//	public ResponseEntity<Resource> serveFile(@PathVariable String filename) {
//		Resource file = storageService.loadAsResource(filename);
//
//		return ResponseEntity.ok()
//				.header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + file.getFilename() + "\"")
//				.body(file);
//	}
}
