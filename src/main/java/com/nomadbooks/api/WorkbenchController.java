package com.nomadbooks.api;

import java.io.IOException;
import java.util.List;

import javax.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.itextpdf.text.DocumentException;
import com.nomadbooks.model.WorkbenchData;
import com.nomadbooks.service.DocumentPreviewService;
import com.nomadbooks.service.DocumentProcessingService;
import com.nomadbooks.service.StorageService;

@Controller
public class WorkbenchController {
	private final StorageService storageService;
	private final DocumentProcessingService documentService;
	private final DocumentPreviewService previewService;

	@Autowired
	public WorkbenchController(StorageService storageService, DocumentProcessingService documentService,
			DocumentPreviewService previewService) {
		this.storageService = storageService;
		this.documentService = documentService;
		this.previewService = previewService;
	}

	@GetMapping("/workbench")
	public String loadWorkbench(String file, float width, float height, ModelMap modelMap) throws IOException {
		final Resource document = storageService.loadAsResource(file);
		documentService.setDocument(document);

		final List<String> pagesImageData = previewService
				.getDocumentPagesImageData(documentService.getDocument().getFile(), 16, null, null, true, true);
		// final String overlaidPagesImageData = previewService.overlayPageImages();
		final String overlaidPagesPreviewLoadingData = previewService.createOverlaidPreviewLoadingImage();

		modelMap.addAttribute("pages", pagesImageData);
		modelMap.addAttribute("overlaid", overlaidPagesPreviewLoadingData);

		return "workbench";
	}

	@GetMapping("/getClearPages")
	@ResponseBody
	public List<String> getClearPageImages(@RequestParam("pageFrom") int pageFrom, @RequestParam("pageTo") int pageTo,
			ModelMap modelMap) throws IOException {
		// return documentService.getDocumentPagesImageData(32, pageFrom, pageTo,
		// false);
		return previewService.getDocumentPagesImageData(documentService.getDocument().getFile(), 64, pageFrom, pageTo,
				false, false);
	}

	// this should be called after getClearPageImages() above
	// or else the images won't be clear
	@GetMapping("/getClearOverlaid")
	@ResponseBody
	public String getClearOverlaidPagess(ModelMap modelMap) throws IOException {
		return previewService.overlayPageImages();
	}

	@PostMapping("/download")
	public ResponseEntity<Resource> downloadBook(@RequestParam("workbenchData") String dataString,
			HttpServletRequest request) throws IOException, DocumentException {
		// parsing the json string
		final WorkbenchData workbenchData = new ObjectMapper().readValue(dataString, WorkbenchData.class);

		// processing the workbench data
		final byte[] processedBookData = documentService.processDocument(workbenchData);

		final String deviceId = request.getSession().getAttribute("device").toString();
		final String originalFileName = request.getSession().getAttribute("fileName").toString();

		final String documentName = documentService.getDocumentNameForDownload(originalFileName, deviceId);

		// https://stackoverflow.com/questions/35680932/download-a-file-from-spring-boot-rest-service
		HttpHeaders header = new HttpHeaders();
		header.add(HttpHeaders.CONTENT_TYPE, "application/download"); // can also set to pdf
		header.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + documentName);
		header.add("Cache-Control", "no-cache, no-store, must-revalidate");
		header.add("Pragma", "no-cache");
		header.add("Expires", "0");

		ByteArrayResource resource = new ByteArrayResource(processedBookData);

		return ResponseEntity.ok().headers(header).contentLength(processedBookData.length).body(resource);
	}
}
