package com.nomadbooks.service;

import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.List;

import javax.imageio.ImageIO;

import org.apache.pdfbox.io.IOUtils;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.PDResources;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.common.PDStream;
import org.apache.pdfbox.pdmodel.graphics.form.PDFormXObject;
import org.apache.pdfbox.rendering.PDFRenderer;
import org.apache.pdfbox.util.Matrix;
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

	public List<String> getDocumentPagesImageData() throws IOException {
		final PDDocument pdDocument = PDDocument.load(this.document.getFile());
		final PDFRenderer renderer = new PDFRenderer(pdDocument);
		final List<String> result = new ArrayList<String>();

		try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
			BufferedImage image = null;
			for (int i = 0; i < pdDocument.getNumberOfPages(); i++) {
				image = renderer.renderImage(i);
				ImageIO.write(image, "jpg", baos);
				result.add(utils.generateImageData(baos));
				baos.reset();
			}
		}

		return result;
	}

//	public void processWorkbenchData(WorkbenchData workbench) throws IOException, DocumentException {
//		InputStream is = document.getInputStream();
//
//		PdfReader.unethicalreading = true;
//		PdfReader reader = new PdfReader(is);
//
//		PdfDictionary pageDict;
//
//		for (int i = 0; i < workbench.getPages().size(); i++) {
//			BookPage currBookPage = workbench.getPages().get(i);
//
//			for (int j = 0; j < currBookPage.getCrops().size(); j++) {
//				CroppedPage currCrop = currBookPage.getCrops().get(j);
//
//				Rectangle pageRect = reader.getPageSize(i + 1);
//
//				float scaleY = (float) (pageRect.getHeight() / currBookPage.getHeight());
//				float scaleX = (float) (pageRect.getWidth() / currBookPage.getWidth());
//
//				float pageRightSide = (float) (currCrop.getX() + (currBookPage.getWidth() * currCrop.getScaleX()));
//
//				float cropLeftUnscaled = (float) (currCrop.getX() - workbench.getViewPort().getWest());
//				float cropRightUnscaled = (float) (pageRightSide - workbench.getViewPort().getEast());
//
//				float cropRight = cropRightUnscaled * scaleX;
//				float cropLeft = cropLeftUnscaled * scaleX;
//
//				Rectangle cropRect = reader.getCropBox(i + 1);
//
//				cropRect.setLeft(cropRect.getLeft() + cropLeft);
//				cropRect.setRight(cropRect.getRight() - cropRight);
//
//				reader.getPageRotation(i + 1);
//
//				pageDict = reader.getPageN(i + 1);
//
//				pageDict.put(PdfName.MEDIABOX, new PdfRectangle(pageRect));
//				pageDict.put(PdfName.CROPBOX, new PdfRectangle(cropRect));
//			}
//		}
//
//		//File out = new File("/home/nitsuj/Desktop/test.pdf");
//		File out = new File("C:\\Users\\bonnj094\\Desktop\\test.pdf");
//		PdfStamper stamper = new PdfStamper(reader, new FileOutputStream(out));
//		stamper.close();
//		reader.close();
//	}

	public void produceDocument(WorkbenchData data) throws IOException {
		PDDocument source = PDDocument.load(document.getInputStream());
		
		float[] workbenchMatrix = extractMatrixValues(data.getMatrix());
		
		List<PDPage> pages = new ArrayList<PDPage>(); 		
		source.getDocumentCatalog().getPages().forEach(pages::add);
		
		// kindle only - TODO: turn into enum
		float screenWidth = 3.56f * 300;
		float screenHeight = 4.8f * 300;	
		
		// set the white 'background' page size equal to device screen size
		PDPage page = new PDPage(new PDRectangle(screenWidth, screenHeight));		
		page.setResources(new PDResources());		

		PDDocument target = new PDDocument();
		target.addPage(page);

		PDFormXObject contentPage = importAsXObject(target, pages.get(0));		
		page.getResources().add(contentPage, "X");

		PDPageContentStream content = new PDPageContentStream(target, page);		
		content.saveGraphicsState();
		
		float scalingFactor = getWorkbenchToDeviceScalingFactor(
				data.getPages().get(0).getWidth(), 
				contentPage.getBBox().getWidth(),
				screenWidth, 
				data.getViewPort().getWidth()
		);
		
		// convert Y position from being top left-based to bottom left-based
		float translateY = screenHeight - (contentPage.getBBox().getHeight() * scalingFactor ) - workbenchMatrix[5];
		
		// x' = ax + cy + e
		// y' = bx + dy + f		
		// 1  = 0  +  0 + 1
		Matrix matrix = new Matrix(
				workbenchMatrix[0] * scalingFactor, // a - scale X
				workbenchMatrix[1], // b	- shear Y
				
				workbenchMatrix[2], // c - shear X
				workbenchMatrix[3] * scalingFactor, // d - scale Y
				
				workbenchMatrix[4], // e - pos Y
				translateY // f -pos Y
		);
		
		//matrix.rotate(Math.toRadians(-20));
		
		content.transform(matrix);
		content.drawForm(contentPage);
		
		content.restoreGraphicsState();
		
		content.close();

		//File out = new File("/home/nitsuj/Desktop/test.pdf");
		//target.save("C:\\Users\\bonnj094\\Desktop\\test - pdfbox.pdf");
		target.save("/home/nitsuj/Desktop/test - pdfbox.pdf");
		target.close();
		source.close();
	}
	
	private float[] extractMatrixValues(List<Number> toExtract) {
		float[] result = new float[toExtract.size()];
		
		for (int i = 0; i < toExtract.size(); i++) 
			result[i] = toExtract.get(i).floatValue();
		
		return result;
	}
	
	private float getWorkbenchToDeviceScalingFactor(float pagePreviewSize, float pdfSize, 
			float screenSize, float viewPortPreviewSize) {
		// get the scale ratio of the actual document size to the page preview size
		float realDocumentToPreviewScaleFactor = pagePreviewSize / pdfSize;
		
		// get the scale ratio of the preview viewport size to device screen size
		float viewportToScreenScaleFactor = screenSize / viewPortPreviewSize;
		
		return realDocumentToPreviewScaleFactor * viewportToScreenScaleFactor;
	}
	
	private PDFormXObject importAsXObject(PDDocument target, PDPage page) throws IOException
	{
	    final InputStream is = page.getContents();
	    if (is != null)
	    {
	        final PDFormXObject xobject = new PDFormXObject(target);

	        OutputStream os = xobject.getPDStream().createOutputStream();
	        try
	        {
	            IOUtils.copy(is, os);
	        }
	        finally
	        {
	            IOUtils.closeQuietly(is);
	            IOUtils.closeQuietly(os);
	        }

	        xobject.setResources(page.getResources());
	        xobject.setBBox(page.getCropBox());

	        return xobject;
	    }
	    return null;
	}

	public void setDocument(Resource document) {
		this.document = document;
	}

}
