package com.nomadbooks.service;

import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import javax.imageio.ImageIO;

import com.itextpdf.text.pdf.PdfArray;
import com.itextpdf.text.pdf.PdfDocument;
import com.itextpdf.text.pdf.PdfPage;
import com.itextpdf.text.pdf.PdfReader;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.rendering.PDFRenderer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

import com.nomadbooks.model.BookPage;
import com.nomadbooks.model.CroppedPage;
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
	
	public byte[] processWorkbenchData(WorkbenchData workbench) throws IOException {
		final PDDocument pdDocument = PDDocument.load(this.document.getFile());	
		final PDFRenderer renderer = new PDFRenderer(pdDocument);	
		
		
		final PdfReader reader = new PdfReader(document.getInputStream());
		final List<String> result = new ArrayList<String>();
		
		final PdfDocument pdfDoc = 
		
		try(ByteArrayOutputStream baos = new ByteArrayOutputStream()){
			for (int i = 0; i < workbench.getPages().size(); i++) {
				final BookPage curPage = workbench.getPages().get(i);
				
				for(int j = 0; j < curPage.getCrops().size(); j++) {
					final CroppedPage curCrop = curPage.getCrops().get(j);
					
					PdfPage page = reader.getPage(i);
					
//					float cropBoxTop = (float)(curCrop.getY() - workbench.getViewPort().getNorth());
//					float cropBoxLeft = (float)(curCrop.getX() - workbench.getViewPort().getWest());				
//					float cropBoxRight = 
//							(float)((curCrop.getX() + (curPage.getWidth() * curCrop.getScaleX())) - workbench.getViewPort().getEast());	
//					float cropBoxBottom = 
//							(float)((curCrop.getY() + (curPage.getHeight() * curCrop.getScaleY())) - workbench.getViewPort().getSouth());	
//					
//					PdfArray cropBox = new PdfArray(new float[] { cropBoxLeft, cropBoxBottom, cropBoxRight, cropBoxTop });
					
				}
			}			
		}
		
		
		return null;
		
	}

	public void setDocument(Resource document) {
		this.document = document;
	}

}
