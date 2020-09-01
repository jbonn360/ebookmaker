package com.nomadbooks.api;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import com.itextpdf.text.DocumentException;
import com.nomadbooks.model.WorkbenchData;
import com.nomadbooks.service.DocumentProcessingService;
import com.nomadbooks.service.StorageService;

@Controller
//@RestController
public class WorkbenchController {
	private final StorageService storageService;
	private final DocumentProcessingService documentService;

	@Autowired
	public WorkbenchController(StorageService storageService, DocumentProcessingService documentService) {
		this.storageService = storageService;
		this.documentService = documentService;
	}

	@GetMapping("/workbench")
	public String loadWorkbench(String file, float width, float height, ModelMap modelMap) throws IOException {
		final Resource document = storageService.loadAsResource(file);
		documentService.setDocument(document);

		List<String> pageImages = documentService.getDocumentPagesImageData();
		modelMap.addAttribute("pages", pageImages);

		return "workbench";
	}

	@PostMapping("/download")
//	public ResponseEntity<Resource> downloadBook(@RequestParam("workbenchData") WorkbenchData data,
//			@RequestParam("targetDir") String targetDirectory) throws IOException, DocumentException {	
	public ResponseEntity<Resource> downloadBook(@RequestBody WorkbenchData data)
			throws IOException, DocumentException {
		final byte[] processedBookData = documentService.processDocument(data);

		// https://stackoverflow.com/questions/35680932/download-a-file-from-spring-boot-rest-service
		HttpHeaders header = new HttpHeaders();
		header.add(HttpHeaders.CONTENT_TYPE, "application/download");
		header.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=test.pdf");
		header.add("Cache-Control", "no-cache, no-store, must-revalidate");
		header.add("Pragma", "no-cache");
		header.add("Expires", "0");

		// Path path = Paths.get(file.getAbsolutePath());
		ByteArrayResource resource = new ByteArrayResource(processedBookData);

		return ResponseEntity.ok().headers(header).contentLength(processedBookData.length)
				.contentType(MediaType.APPLICATION_OCTET_STREAM).body(resource);
	}

}
