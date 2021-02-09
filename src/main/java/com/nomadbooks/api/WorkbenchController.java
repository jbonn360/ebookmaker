package com.nomadbooks.api;

import java.io.IOException;
import java.util.List;

import javax.servlet.http.HttpSession;

import org.apache.pdfbox.pdmodel.PDDocument;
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
import org.springframework.web.bind.annotation.SessionAttribute;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.itextpdf.text.DocumentException;
import com.nomadbooks.model.PdfDocument;
import com.nomadbooks.model.WorkbenchData;
import com.nomadbooks.service.DocumentPreviewService;
import com.nomadbooks.service.DocumentProcessingService;
import com.nomadbooks.service.MemoryStorageService;
import com.nomadbooks.utils.SessionParams;
import com.nomadbooks.utils.Utils;

@Controller
public class WorkbenchController {
	private final MemoryStorageService storageService;
	private final DocumentProcessingService documentService;
	private final DocumentPreviewService previewService;
	private final Utils utils;

	@Autowired
	public WorkbenchController(MemoryStorageService storageService, DocumentProcessingService documentService,
			DocumentPreviewService previewService, Utils utils) {
		this.storageService = storageService;
		this.documentService = documentService;
		this.previewService = previewService;
		this.utils = utils;
	}

	@GetMapping("/workbench")
	public String loadWorkbench(float width, float height, ModelMap modelMap, HttpSession session) throws IOException {
		// final PdfDocument document = storageService.load();
		final PDDocument pdDocument = (PDDocument) session.getAttribute(SessionParams.PD_DOCUMENT.value());

		// if doc is null go to home page
		if (pdDocument == null)
			return "redirect:/";

		// documentService.setDocument(document);
		documentService.setDocument(pdDocument);

		final short ppi = 16;

		final boolean isNewBook = utils.getBooleanSessionAttributeValue(SessionParams.IS_NEW_BOOK.value(), session);

		final List<String> pagesImageData = previewService.getDocumentPagesImageData(pdDocument, ppi, null, null,
				isNewBook, true);
		final String overlaidPagesPreviewLoadingData = previewService.createOverlaidPlaceholderImage();

		session.setAttribute(SessionParams.IS_NEW_BOOK.value(), false);

		modelMap.addAttribute("pages", pagesImageData);
		modelMap.addAttribute("overlaid", overlaidPagesPreviewLoadingData);

		return "workbench";
	}

	@GetMapping("/getClearPages")
	@ResponseBody
	public List<String> getClearPageImages(@RequestParam("pageFrom") int pageFrom, @RequestParam("pageTo") int pageTo,
			ModelMap modelMap, final @SessionAttribute("pdDocument") PDDocument pdDocument) throws IOException {
		final short ppi = 32;

		return previewService.getDocumentPagesImageData(pdDocument, ppi, pageFrom, pageTo, false, false);
	}

	// this should be called after getClearPageImages() above
	// or else the images won't be clear
	@GetMapping("/getClearOverlaid")
	@ResponseBody
	public String getOverlaidPages(ModelMap modelMap) throws IOException {
		return previewService.overlayPageImages();
	}

	@PostMapping("/download")
	public ResponseEntity<Resource> downloadBook(final @RequestParam("workbenchData") String dataString,
			final @SessionAttribute("device") String deviceId,
			final @SessionAttribute("documentFileName") String originalFileName) throws IOException, DocumentException {

		// parsing the json string
		final WorkbenchData workbenchData = new ObjectMapper().readValue(dataString, WorkbenchData.class);

		// processing the workbench data
		final byte[] processedBookData = documentService.processDocument(workbenchData);

		// constructing the filename
		final String documentName = documentService.getDocumentNameForDownload(deviceId, originalFileName);

		final HttpHeaders header = new HttpHeaders();
		header.add(HttpHeaders.CONTENT_TYPE, "application/download"); // can also set to pdf
		header.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + documentName);
		header.add("Cache-Control", "no-cache, no-store, must-revalidate");
		header.add("Pragma", "no-cache");
		header.add("Expires", "0");

		final ByteArrayResource resource = new ByteArrayResource(processedBookData);

		return ResponseEntity.ok().headers(header).contentLength(processedBookData.length).body(resource);
	}
}
