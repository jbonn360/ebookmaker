package com.nomadbooks.api;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

import org.apache.commons.io.FileUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.InputStreamResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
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

	@PostMapping("/download1")
//	public ResponseEntity<Resource> downloadBook(@RequestParam("workbenchData") WorkbenchData data,
//			@RequestParam("targetDir") String targetDirectory) throws IOException, DocumentException {	
	public ResponseEntity<Resource> downloadBook(@RequestBody WorkbenchData data)
			throws IOException, DocumentException {
		final byte[] processedBookData = documentService.processDocument(data);
		
		//FileUtils.writeByteArrayToFile(new File("C:\\Users\\jbonn\\Desktop\\direct.pdf"), processedBookData);

		// https://stackoverflow.com/questions/35680932/download-a-file-from-spring-boot-rest-service
		HttpHeaders header = new HttpHeaders();
		//header.add(HttpHeaders.CONTENT_TYPE, "application/download");
		header.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=test.pdf");
		header.add("Cache-Control", "no-cache, no-store, must-revalidate");
		header.add("Pragma", "no-cache");
		header.add("Expires", "0");

		// Path path = Paths.get(file.getAbsolutePath());
		ByteArrayResource resource = new ByteArrayResource(processedBookData);

		return ResponseEntity.ok().headers(header).contentLength(processedBookData.length)
				.contentType(MediaType.APPLICATION_PDF).body(resource);
				//.contentType(MediaType.APPLICATION_OCTET_STREAM).body(resource);
	}
	
	@RequestMapping(value="/download", method=RequestMethod.POST)
	public ResponseEntity<byte[]> getPDF(@RequestBody WorkbenchData data) throws IOException {
	    byte[] contents = documentService.processDocument(data);
	    
	    FileUtils.writeByteArrayToFile(new File("C:\\Users\\jbonn\\Desktop\\good.pdf"), contents);

	    HttpHeaders headers = new HttpHeaders();
	    //headers.setContentType(MediaType.APPLICATION_PDF);
	    headers.add(HttpHeaders.CONTENT_TYPE, "application/pdf; charset=windows-1252"); 
	    // Here you have to set the actual filename of your pdf
	    String filename = "output.pdf";
	    //headers.setContentDispositionFormData(filename, filename);
	    headers.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=test.pdf");
	    headers.setCacheControl("must-revalidate, post-check=0, pre-check=0");
	    ResponseEntity<byte[]> response = new ResponseEntity<>(contents, headers, HttpStatus.OK);
	    return response;
	}

	@RequestMapping(value="/downloadTest", method=RequestMethod.POST)
	public ResponseEntity<byte[]> getPDFTest() throws IOException {
	    //byte[] contents = documentService.processDocument(data);
	    
	    //FileUtils.writeByteArrayToFile(new File("C:\\Users\\jbonn\\Desktop\\good.pdf"), contents);

		File file = new File("C:\\Users\\jbonn\\Desktop\\good.pdf");
		byte[] contents = FileUtils.readFileToByteArray(file);
		
	    HttpHeaders headers = new HttpHeaders();
	    //headers.setContentType(MediaType.APPLICATION_PDF);
	    headers.add(HttpHeaders.CONTENT_TYPE, "application/pdf; charset=windows-1252"); 
	    // Here you have to set the actual filename of your pdf
	    String filename = "output.pdf";
	    //headers.setContentDispositionFormData(filename, filename);
	    headers.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=test.pdf");
	    headers.setCacheControl("must-revalidate, post-check=0, pre-check=0");
	    ResponseEntity<byte[]> response = new ResponseEntity<>(contents, headers, HttpStatus.OK);
	    return response;
	}
	
}
