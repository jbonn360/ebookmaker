package com.nomadbooks.service;

import java.io.IOException;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.springframework.context.annotation.Scope;
import org.springframework.context.annotation.ScopedProxyMode;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.nomadbooks.model.PdfDocument;

@Scope(value = "session", proxyMode = ScopedProxyMode.TARGET_CLASS)
@Service
public class MemoryStorageService implements StorageService {
	private PdfDocument document;

	public MemoryStorageService() {
	}

	@Override
	public void store(MultipartFile file) throws IOException {
		int pages = -1;
		try (PDDocument pdDoc = PDDocument.load(file.getBytes())) {
			pages = pdDoc.getNumberOfPages();
		}

		this.document = new PdfDocument(file.getBytes(), file.getOriginalFilename(), file.getSize(), pages);
	}

	@Override
	public PdfDocument load() {
		return document;
	}

}
