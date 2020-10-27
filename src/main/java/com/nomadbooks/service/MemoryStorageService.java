package com.nomadbooks.service;

import java.io.IOException;

import javax.servlet.http.HttpSession;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.nomadbooks.model.PdfDocument;

@Service
public class MemoryStorageService implements StorageService {
	private HttpSession session;

	public MemoryStorageService(HttpSession session) {
		this.session = session;
	}

	@Override
	public void store(MultipartFile file) throws IOException {		
		int pages = -1;
		try(PDDocument pdDoc = PDDocument.load(file.getBytes())){
			pages = pdDoc.getNumberOfPages();
		}
		
		final PdfDocument document = 
				new PdfDocument(file.getBytes(), file.getOriginalFilename(), file.getSize(), pages);
		
		session.setAttribute("document", document);
	}

	@Override
	public PdfDocument load() {
		return (PdfDocument) session.getAttribute("document");
	}

}
