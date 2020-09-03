package com.nomadbooks.api;

import java.io.IOException;

import javax.servlet.http.HttpServletRequest;

import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.multipart.MultipartFile;

import com.nomadbooks.exception.StorageFileNotFoundException;
import com.nomadbooks.model.ScreenSize;
import com.nomadbooks.service.DeviceInfoService;
import com.nomadbooks.service.StorageService;
import com.nomadbooks.utils.Utils;

@Controller
//@RestController
public class FileUploadController {
	private final StorageService storageService;
	private final DeviceInfoService deviceService;
	private final Utils utils;

	@Autowired
	public FileUploadController(StorageService storageService, DeviceInfoService deviceService, Utils utils) {
		this.storageService = storageService;
		this.deviceService = deviceService;
		this.utils = utils;
	}

	@GetMapping("/")
	public String loadHomePage() throws IOException {
		return "home";
	}

	@ResponseBody
	@PostMapping("/upload")
	public ResponseEntity<Object> handleFileUpload(@RequestParam("file") MultipartFile file, String device, float width,
			float height, HttpServletRequest request) {
		final String generatedFileName = storageService.store(file);		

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

		// saving session
		request.getSession().setAttribute("device", deviceInfo);
		request.getSession().setAttribute("fileName", file.getResource().getFilename());

		final String workbenchUrl = String.format("/workbench?file=%s&width=%.2f&height=%.2f", generatedFileName, width,
				height);

		final JSONObject json = new JSONObject();
		json.put("callback", workbenchUrl);

		return new ResponseEntity<Object>(json.toString(), HttpStatus.CREATED);
	}

	@PostMapping("/remove")
	public void removeUploadedFile(@RequestParam("fileName") String fileName) {
		storageService.delete(fileName);
	}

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
