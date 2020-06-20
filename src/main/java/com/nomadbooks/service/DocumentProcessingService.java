package com.nomadbooks.service;

import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

import javax.imageio.ImageIO;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.rendering.PDFRenderer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

import com.itextpdf.text.DocumentException;
import com.itextpdf.text.Rectangle;
import com.itextpdf.text.pdf.PdfArray;
import com.itextpdf.text.pdf.PdfDictionary;
import com.itextpdf.text.pdf.PdfName;
import com.itextpdf.text.pdf.PdfNumber;
import com.itextpdf.text.pdf.PdfReader;
import com.itextpdf.text.pdf.PdfRectangle;
import com.itextpdf.text.pdf.PdfStamper;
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
	
	public void processWorkbenchData(WorkbenchData workbench) throws IOException, DocumentException {
		InputStream is = document.getInputStream();
		
		PdfReader.unethicalreading = true;
        PdfReader reader = new PdfReader(is);        
        
        PdfDictionary pageDict;
        
        for (int i = 0; i < workbench.getPages().size(); i++) { 
        	BookPage currBookPage = workbench.getPages().get(i);
        	
        	for(int j = 0; j < currBookPage.getCrops().size(); j++) { 
        		CroppedPage currCrop = currBookPage.getCrops().get(j);
        		
                Rectangle pageRect = reader.getPageSize(i + 1);
                
                float scaleY = (float) (pageRect.getHeight() / currBookPage.getHeight());
                float scaleX = (float) (pageRect.getWidth() / currBookPage.getWidth());
                
                float pageRightSide = (float) (currCrop.getX() + (currBookPage.getWidth() * currCrop.getScaleX()));
                
                float cropLeftUnscaled = (float) (currCrop.getX() - workbench.getViewPort().getWest());
                float cropRightUnscaled = (float) (pageRightSide - workbench.getViewPort().getEast());
                
                float cropRight = cropRightUnscaled * scaleX;
                float cropLeft = cropLeftUnscaled * scaleX;              
                                
                Rectangle cropRect = reader.getCropBox(i + 1);
                
                cropRect.setLeft(cropRect.getLeft() + cropLeft);
                cropRect.setRight(cropRect.getRight() - cropRight);
                
                reader.getPageRotation(i + 1);

                pageDict = reader.getPageN(i + 1);
                
                pageDict.put(PdfName.MEDIABOX, new PdfRectangle(pageRect));           
                pageDict.put(PdfName.CROPBOX, new PdfRectangle(cropRect));
        	}        	
        }
        
        PdfStamper stamper = new PdfStamper(reader, new FileOutputStream(
        		new File("/home/nitsuj/Desktop/test.pdf")
        ));
        stamper.close();
        reader.close();
    }
		
		/*
		 * final PDDocument pdDocument = PDDocument.load(this.document.getFile()); final
		 * PDFRenderer renderer = new PDFRenderer(pdDocument);
		 * 
		 * 
		 * final PdfReader reader = new PdfReader(document.getInputStream()); final
		 * List<String> result = new ArrayList<String>();
		 */
		
		//final PdfDocument pdfDoc = 
		
		/*
		 * try(ByteArrayOutputStream baos = new ByteArrayOutputStream()){ for (int i =
		 * 0; i < workbench.getPages().size(); i++) { final BookPage curPage =
		 * workbench.getPages().get(i);
		 * 
		 * for(int j = 0; j < curPage.getCrops().size(); j++) { final CroppedPage
		 * curCrop = curPage.getCrops().get(j);
		 * 
		 * PdfRectangle cropRect = new PdfRectangle(50, 50, 500, 500);
		 * 
		 * PdfDictionary pageDict = reader.getPageN(i); pageDict.put(PdfName.CROPBOX,
		 * cropRect);
		 */
					
					
					
//					float cropBoxTop = (float)(curCrop.getY() - workbench.getViewPort().getNorth());
//					float cropBoxLeft = (float)(curCrop.getX() - workbench.getViewPort().getWest());				
//					float cropBoxRight = 
//							(float)((curCrop.getX() + (curPage.getWidth() * curCrop.getScaleX())) - workbench.getViewPort().getEast());	
//					float cropBoxBottom = 
//							(float)((curCrop.getY() + (curPage.getHeight() * curCrop.getScaleY())) - workbench.getViewPort().getSouth());	
//					
//					PdfArray cropBox = new PdfArray(new float[] { cropBoxLeft, cropBoxBottom, cropBoxRight, cropBoxTop });
//					
//				}
//			}			
//		}
//		
//		
//		return null;
//		
//	}

	public void setDocument(Resource document) {
		this.document = document;
	}

}
