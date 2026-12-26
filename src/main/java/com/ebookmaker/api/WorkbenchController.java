package com.ebookmaker.api;

import java.io.IOException;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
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

import com.ebookmaker.model.BookPage;
import com.ebookmaker.model.Device;
import com.ebookmaker.model.PdfDocument;
import com.ebookmaker.service.DocumentPreviewService;
import com.ebookmaker.service.WorkbenchDownloadService;
import com.ebookmaker.service.WorkbenchSessionService;
import com.ebookmaker.utils.SessionParams;

@Controller
public class WorkbenchController {
	private final DocumentPreviewService previewService;
	private final WorkbenchSessionService sessionService;
	private final WorkbenchDownloadService downloadService;

	@Value("${app.workbench.preview-image-ppi.init}")
	private short previewInitPpi;

	@Value("${app.workbench.preview-image-ppi.final}")
	private short previewFinalPpi;

	@Value("${app.workbench.min-screen-size}")
	private short minScreenSize;

	@Value("${app.workbench.max-screen-size}")
	private short maxScreenSize;

	@Autowired
	public WorkbenchController(final DocumentPreviewService previewService, final WorkbenchSessionService sessionService,
			final WorkbenchDownloadService downloadService) {
		this.previewService = previewService;
		this.sessionService = sessionService;
		this.downloadService = downloadService;
	}

	@GetMapping("/workbench")
	public String loadWorkbench(final @Nullable Integer width, final @Nullable Integer height, final ModelMap modelMap,
			final HttpSession session) throws IOException {
		final var pdfDocument = (PdfDocument) session.getAttribute(SessionParams.PDF_DOCUMENT);

		// if doc is null go to home page
		if (pdfDocument == null || width == null || height == null)
			return "redirect:/";

		// if url parameters don't satisfy min/max requirements
		if (width.shortValue() < minScreenSize || height.shortValue() < minScreenSize
				|| width.shortValue() > maxScreenSize || height.shortValue() > maxScreenSize)
			return "redirect:/";
		
		modelMap.addAllAttributes(sessionService.prepareWorkbench(pdfDocument, session, previewInitPpi));

		return "workbench";
	}

	@ExceptionHandler(NumberFormatException.class)
	public String handleNumberFormatException(final NumberFormatException exc) {
		return "redirect:/";
	}

	@GetMapping("/getClearPages")
	@ResponseBody
	public List<String> getClearPageImages(final @RequestParam("pageFrom") int pageFrom, final @RequestParam("pageTo") int pageTo,
			final @SessionAttribute(SessionParams.PDF_DOCUMENT) PdfDocument pdfDocument) throws IOException {
		return previewService.getDocumentPagesImageData(pdfDocument.getBytearray(), previewFinalPpi, pageFrom,
				pageTo, false, false);
	}

	// this should be called after getClearPageImages() above
	// or else the images won't be clear
	@GetMapping("/getClearOverlaid")
	@ResponseBody
	public String getOverlaidPages(final @SessionAttribute(SessionParams.PDF_DOCUMENT) PdfDocument pdfDocument) throws IOException {
		return previewService.overlayPageImages(pdfDocument.getBytearray());
	}

	@PostMapping("/download")
	public ResponseEntity<Resource> downloadBook(final @RequestParam("workbenchData") String dataString,
			final @SessionAttribute("device") Device device,
			final @SessionAttribute("pdfDocument") PdfDocument pdfDocument, final HttpSession httpSession)
			throws IOException {

		final var download = downloadService.prepareDownload(dataString, device, pdfDocument, httpSession);
		final var headers = new HttpHeaders();
		
		headers.add(HttpHeaders.CONTENT_TYPE, "application/download");
		headers.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + download.getName());
		headers.add("Cache-Control", "no-cache, no-store, must-revalidate");
		headers.add("Pragma", "no-cache");
		headers.add("Expires", "0");

		final var resource = new ByteArrayResource(download.getBytes());
		return ResponseEntity.ok().headers(headers).contentLength(download.getBytes().length).body(resource);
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
