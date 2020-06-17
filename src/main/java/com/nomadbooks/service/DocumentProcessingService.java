package com.nomadbooks.service;

import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import javax.imageio.ImageIO;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.rendering.PDFRenderer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

import com.nomadbooks.model.WorkbenchData;
import com.nomadbooks.utils.Utils;

@Service
public class DocumentProcessingService {	
	private Resource document;
	private final Utils utils;

	@Autowired
	public DocumentProcessingService(Utils utils) {
		this.utils = utils;
	}
	
	public List<String> getDocumentPagesImageData() throws IOException{
		final PDDocument pdDocument = PDDocument.load(this.document.getFile());		
		final PDFRenderer renderer = new PDFRenderer(pdDocument);	
		final List<String> result = new ArrayList<String>();
		
		try(ByteArrayOutputStream baos = new ByteArrayOutputStream()){
			BufferedImage image = null;
			for(int i = 0; i < pdDocument.getNumberOfPages(); i++) {
				image = renderer.renderImage(i);			
				ImageIO.write(image, "jpg", baos);
				result.add(utils.generateImageData(baos));
				baos.reset();
			}
		}		
		
		return result;
	}
	
	public void processWorkbenchData(WorkbenchData workbench) {
		
		
	}

	public void setDocument(Resource document) {
		this.document = document;
	}

}
