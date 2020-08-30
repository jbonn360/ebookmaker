package com.nomadbooks.api;

import java.io.IOException;
import java.util.Map;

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
import com.nomadbooks.service.StorageService;
import com.nomadbooks.utils.Utils;

@Controller
//@RestController
public class FileUploadController {

	private final StorageService storageService;

	@Autowired
	public FileUploadController(StorageService storageService) {
		this.storageService = storageService;
	}

	@GetMapping("/")
	public String loadHomePage() throws IOException {
		return "home";
	}

	@ResponseBody
	@PostMapping("/upload")
	public ResponseEntity<Object> handleFileUpload(@RequestParam("file") MultipartFile file, String device, float width, float height) {
		String generatedFileName = storageService.store(file);

		if (!device.equals("custom")) {
			Map<String, ScreenSize> supprtedDevices = new Utils().getDeviceScreenSizeList();
			ScreenSize deviceSize = supprtedDevices.get(device);
			width = deviceSize.getWidth();
			height = deviceSize.getHeight();
		}

		String workbenchUrl = String.format("/workbench?file=%s&width=%.2f&height=%.2f", generatedFileName, width, height);

		JSONObject json = new JSONObject();
		json.put("callback", workbenchUrl);

		return new ResponseEntity<Object>(json.toString(), HttpStatus.CREATED);

	}

	@PostMapping("/remove")
	public void removeUploadedFile(@RequestParam("fileName") String fileName) {
		storageService.delete(fileName);
	}

	@GetMapping("/files/{filename:.+}")
	@ResponseBody
	public ResponseEntity<Resource> serveFile(@PathVariable String filename) {
		Resource file = storageService.loadAsResource(filename);

		return ResponseEntity.ok()
				.header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + file.getFilename() + "\"")
				.body(file);
	}

	@ExceptionHandler(StorageFileNotFoundException.class)
	public ResponseEntity<?> handleStorageFileNotFound(StorageFileNotFoundException exc) {
		return ResponseEntity.notFound().build();
	}

}
