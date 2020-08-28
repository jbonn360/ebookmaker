package com.nomadbooks.api;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.ModelAndView;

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
	public String test(String file, int width, int height, ModelMap modelMap) throws IOException {		
		final Resource document = storageService.loadAsResource(file);
		
		documentService.setDocument(document);
		
		List<String> images = documentService.getDocumentPagesImageData();
		
		modelMap.addAttribute("pages", images);
		//modelMap.addAttribute("device", device);
		
		return "workbench";
	}

	@GetMapping("/ws/{filename:.+}")
//	@ResponseBody
	public String loadDocumentPreview(@PathVariable String filename, ModelMap modelMap) throws IOException {
		final Resource document = storageService.loadAsResource(filename);

		documentService.setDocument(document);

		final List<String> images = documentService.getDocumentPagesImageData();

		// return images;

		modelMap.addAttribute("pages", images);

		return "workspace";

		/*
		 * return ResponseEntity.ok().header(HttpHeaders.CONTENT_DISPOSITION,
		 * "attachment; filename=\"" + file.getFilename() + "\"").body(file);
		 */
	}

	@PostMapping("/processData")
	public void processWorkbenchData(@RequestBody WorkbenchData data) throws IOException, DocumentException {
		documentService.processDocument(data);
	}

}
