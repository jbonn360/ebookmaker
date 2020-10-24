package com.nomadbooks.service;

import java.io.IOException;

import org.springframework.web.multipart.MultipartFile;

import com.nomadbooks.model.PdfDocument;

public interface StorageService {

	/* void init(); */

	/* String store(MultipartFile file); */
	
//	boolean delete(String fileName);

//	Stream<Path> loadAll();
//
//	Path load(String filename);
//
//	Resource loadAsResource(String filename);
//
//	void deleteAll();
	
	void store(MultipartFile document) throws IOException;
	
	PdfDocument load();
}
