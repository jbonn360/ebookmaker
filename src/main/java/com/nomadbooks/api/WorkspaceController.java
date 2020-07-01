package com.nomadbooks.api;

import java.io.IOException;
import java.util.List;
import java.util.Map;

import org.ghost4j.renderer.RendererException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.itextpdf.text.DocumentException;
import com.nomadbooks.model.ViewPort;
import com.nomadbooks.model.WorkbenchData;
import com.nomadbooks.service.DocumentProcessingService;
import com.nomadbooks.service.StorageService;

@Controller
public class WorkspaceController {
	private final StorageService storageService;
	private final DocumentProcessingService documentService;

	@Autowired
	public WorkspaceController(StorageService storageService, DocumentProcessingService documentService) {
		this.storageService = storageService;
		this.documentService = documentService;
	}

//	-------------------TODO: END MY MISERABLE EXISTENCE WHEN DONE PL0X ------------------------------------
	@GetMapping("/ws")
	public String testWs(ModelMap modelMap) throws IOException {
		final Resource document = storageService.loadAsResource("test.pdf");

		documentService.setDocument(document);

		final List<String> images = documentService.getDocumentPagesImageData();
		// return images;

		modelMap.addAttribute("pages", images);

		return "workspace";
	}

	@GetMapping("/workbench")
	public String testTestWs(ModelMap modelMap) throws IOException {
		//final Resource document = storageService.loadAsResource("test.pdf");
		final Resource document = storageService.loadAsResource("An Enquiry.pdf");
		
		documentService.setDocument(document);

		//final List<String> images = documentService.getDocumentPagesImageData();
		// return images;
		
		List<String> images = null;
		//try {
			images = documentService.getDocumentPagesImageData2();
		//} catch (RendererException | org.ghost4j.document.DocumentException e) {
			// TODO Auto-generated catch block
		//	e.printStackTrace();
		//}

		modelMap.addAttribute("pages", images);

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
