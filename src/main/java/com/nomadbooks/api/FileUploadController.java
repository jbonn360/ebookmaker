package com.nomadbooks.api;

import java.io.IOException;
import java.sql.Timestamp;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.multipart.MultipartFile;

import com.nomadbooks.exception.StorageFileNotFoundException;
import com.nomadbooks.model.PdfDocument;
import com.nomadbooks.model.ScreenSize;
import com.nomadbooks.service.AnalyticsService;
import com.nomadbooks.service.DeviceInfoService;
import com.nomadbooks.service.MemoryStorageService;
import com.nomadbooks.service.StorageService;
import com.nomadbooks.utils.Utils;

//@Scope("session")
@Controller
//@RestController
public class FileUploadController {
	//private StorageService storageService;
	private MemoryStorageService storageService;
	private final DeviceInfoService deviceService;
	private final Utils utils;

	private final AnalyticsService analyticsService;

	@Autowired
	public FileUploadController(MemoryStorageService storageService, DeviceInfoService deviceService, Utils utils,
			AnalyticsService analyticsService) {
		this.storageService = storageService;
		this.deviceService = deviceService;
		this.utils = utils;

		this.analyticsService = analyticsService;
	}

	@GetMapping("/")
	public String loadHomePage(HttpSession session) throws IOException {
		analyticsService.getOrCreateSessionIdIfNotExist(session);

		return "home";
	}

	@ResponseBody
	@PostMapping("/upload")
	public ResponseEntity<Object> handleFileUpload(@RequestParam("file") MultipartFile file, String device, float width,
			float height, HttpServletRequest request) throws IOException {
		//storageService = new MemoryStorageService(/* request.getSession() */);
		storageService.store(file);

		String deviceInfo = null;
		if (device.equals("custom")) {
			deviceInfo = deviceService.produceCustomDeviceName(width, height, "px"); // todo: get unit from UI
		} else {
			// check for invalid device name
			if (utils.getDeviceFullName(device) == null)
				return ResponseEntity.badRequest().build();

			deviceInfo = device;

			final ScreenSize deviceSize = deviceService.getScreenSizeForDevice(device);
			width = deviceSize.getWidth();
			height = deviceSize.getHeight();
		}

		// saving session data
		request.getSession().setAttribute("device", deviceInfo);
		request.getSession().setAttribute("isNewBook", true);
		request.getSession().setAttribute("pdDocument", PDDocument.load(storageService.load().getBytearray()));

		PdfDocument document = storageService.load();
		int sessionId = analyticsService.getOrCreateSessionIdIfNotExist(request.getSession());
		analyticsService.addUploadSessionData(sessionId, new Timestamp(System.currentTimeMillis()), 
				document.getPages(), document.getFileSize(), deviceInfo);
		
		// redirecting to workbench
		final String workbenchUrl = String.format("/workbench?width=%.2f&height=%.2f", width, height);

		final JSONObject json = new JSONObject();
		json.put("callback", workbenchUrl);

		return new ResponseEntity<Object>(json.toString(), HttpStatus.CREATED);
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

	@ExceptionHandler(StorageFileNotFoundException.class)
	public ResponseEntity<?> handleStorageFileNotFound(StorageFileNotFoundException exc) {
		return ResponseEntity.notFound().build();
	}

}
