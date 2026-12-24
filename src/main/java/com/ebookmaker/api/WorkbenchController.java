package com.ebookmaker.api;

import java.io.IOException;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.sql.Timestamp;
import java.util.List;

import javax.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.SessionAttribute;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ebookmaker.model.BookPage;
import com.ebookmaker.model.Device;
import com.ebookmaker.model.PdfDocument;
import com.ebookmaker.model.WorkbenchData;
import com.ebookmaker.service.AnalyticsService;
import com.ebookmaker.service.DocumentPreviewService;
import com.ebookmaker.service.DocumentProcessingService;
import com.ebookmaker.utils.SessionParams;
import com.ebookmaker.utils.Utils;

@Controller
public class WorkbenchController {
	private final DocumentProcessingService documentService;
	private final DocumentPreviewService previewService;
	private final AnalyticsService analyticsService;
	private final Utils utils;

	@Value("${app.workbench.preview-image-ppi.init}")
	private short previewInitPpi;

	@Value("${app.workbench.preview-image-ppi.final}")
	private short previewFinalPpi;

	@Value("${app.workbench.min-screen-size}")
	private short minScreenSize;

	@Value("${app.workbench.max-screen-size}")
	private short maxScreenSize;

	@Autowired
	public WorkbenchController(DocumentProcessingService documentService, DocumentPreviewService previewService,
			AnalyticsService analyticsService, Utils utils) {
		this.documentService = documentService;
		this.previewService = previewService;
		this.analyticsService = analyticsService;

		this.utils = utils;
	}

	@GetMapping("/workbench")
	public String loadWorkbench(@Nullable Integer width, @Nullable Integer height, ModelMap modelMap,
			HttpSession session) throws IOException {
		final PdfDocument pdfDocument = (PdfDocument) session.getAttribute(SessionParams.PDF_DOCUMENT);

		// if doc is null go to home page
		if (pdfDocument == null || width == null || height == null)
			return "redirect:/";

		// if url parameters don't satisfy min/max requirements
		if (width.shortValue() < minScreenSize || height.shortValue() < minScreenSize
				|| width.shortValue() > maxScreenSize || height.shortValue() > maxScreenSize)
			return "redirect:/";
		
		analyticsService.logWorkbenchOpenTime((int) session.getAttribute(SessionParams.ANALYTICS_SESSION_ID),
				new Timestamp(System.currentTimeMillis()));

		final boolean isNewBook = utils.getBooleanSessionAttributeValue(SessionParams.IS_NEW_BOOK, session);

		final List<String> pagesImageData = previewService.getDocumentPagesImageData(pdfDocument.getBytearray(),
				previewInitPpi, null, null, isNewBook, true);
		final String overlaidPagesPreviewLoadingData = previewService.createOverlaidPlaceholderImage(pdfDocument.getBytearray());

		if (isNewBook)
			session.setAttribute(SessionParams.WORKBENCH_PROGRESS, null);

		session.setAttribute(SessionParams.IS_NEW_BOOK, false);

		modelMap.addAttribute("pages", pagesImageData);
		modelMap.addAttribute("overlaid", overlaidPagesPreviewLoadingData);

		return "workbench";
	}

	@ExceptionHandler(NumberFormatException.class)
	public String handleNumberFormatException(NumberFormatException exc) {
		return "redirect:/";
	}

	@GetMapping("/getClearPages")
	@ResponseBody
	public List<String> getClearPageImages(@RequestParam("pageFrom") int pageFrom, @RequestParam("pageTo") int pageTo,
			@SessionAttribute(SessionParams.PDF_DOCUMENT) PdfDocument pdfDocument) throws IOException {
		return previewService.getDocumentPagesImageData(pdfDocument.getBytearray(), previewFinalPpi, pageFrom,
				pageTo, false, false);
	}

	// this should be called after getClearPageImages() above
	// or else the images won't be clear
	@GetMapping("/getClearOverlaid")
	@ResponseBody
	public String getOverlaidPages(@SessionAttribute(SessionParams.PDF_DOCUMENT) PdfDocument pdfDocument) throws IOException {
		return previewService.overlayPageImages(pdfDocument.getBytearray());
	}

	@PostMapping("/download")
	public ResponseEntity<Resource> downloadBook(final @RequestParam("workbenchData") String dataString,
			final @SessionAttribute("device") Device device,
			final @SessionAttribute("pdfDocument") PdfDocument pdfDocument, final HttpSession httpSession)
			throws IOException {

		// parsing the json string
		final WorkbenchData workbenchData = new ObjectMapper().readValue(dataString, WorkbenchData.class);

		// processing the workbench data
		final byte[] processedBookData = documentService.processDocument(pdfDocument.getBytearray(), workbenchData);

		// constructing the filename
		final String documentName = documentService.getDocumentNameForDownload(device.getName(),
				pdfDocument.getFileName());

		// saving analytics log to database
		final Timestamp now = new Timestamp(System.currentTimeMillis());
		analyticsService.logDownloadSessionData(workbenchData, now, httpSession);

		// generating the headers and downloadable file bytes
		final HttpHeaders header = new HttpHeaders();
		header.add(HttpHeaders.CONTENT_TYPE, "application/download"); // can also set to pdf
		header.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + documentName);
		header.add("Cache-Control", "no-cache, no-store, must-revalidate");
		header.add("Pragma", "no-cache");
		header.add("Expires", "0");

		final ByteArrayResource resource = new ByteArrayResource(processedBookData);

		return ResponseEntity.ok().headers(header).contentLength(processedBookData.length).body(resource);
	}

	// Receives log messages from frontend and logs them on backend
	// @PostMapping("/workbench/log")
	@ResponseBody
	public String logMessage(@RequestBody String message) {
		System.out.println(URLDecoder.decode(message, StandardCharsets.UTF_8));
		return "success";
	}

	@PostMapping("/workbench/progress")
	@ResponseStatus(code = HttpStatus.OK)
	public void saveWorkbenchProgress(final @RequestBody BookPage[] wbProgress, final HttpSession session) {
		session.setAttribute("wbProgress", wbProgress);
	}

	@GetMapping("/workbench/progress")
	@ResponseBody
	public BookPage[] getWorkbenchProgress(final @Nullable @SessionAttribute("wbProgress") BookPage[] wbProgress) {
		return wbProgress;
	}
}
