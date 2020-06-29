package com.nomadbooks.service;

import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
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
import org.apache.pdfbox.pdmodel.graphics.form.PDFormXObject;
import org.apache.pdfbox.rendering.PDFRenderer;
import org.apache.pdfbox.util.Matrix;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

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

	public void processDocument(WorkbenchData data) throws IOException {
		PDDocument source = PDDocument.load(document.getInputStream());

		List<PDPage> pages = new ArrayList<PDPage>();
		source.getDocumentCatalog().getPages().forEach(pages::add);

		// kindle only - TODO: turn into enum
		float screenWidth = 3.56f * 300;
		float screenHeight = 4.8f * 300;

		// set the white 'background' page size equal to device screen size
		PDPage backgroundPage = new PDPage(new PDRectangle(screenWidth, screenHeight));
		backgroundPage.setResources(new PDResources());

		PDDocument target = new PDDocument();
		target.addPage(backgroundPage);

		PDFormXObject contentPage = importAsXObject(target, pages.get(0));
		backgroundPage.getResources().add(contentPage, "X");

		PDPageContentStream content = new PDPageContentStream(target, backgroundPage, PDPageContentStream.AppendMode.PREPEND, false, false);
		content.saveGraphicsState();

		// the width of the current page housing the page contents
		float contentPageWidth = contentPage.getBBox().getWidth();
		float contentPageHeight = contentPage.getBBox().getHeight();

		// the current cropped version of the book page
		CroppedPage currentCrop = data.getPages().get(0).getCrops().get(0);

		// the scaling factor to go from workbench viewport size to device screen size
		float workbenchScalingFactor = getWorkbenchToDeviceScalingFactor(screenWidth, data.getViewPort().getWidth());
			
		//scale
		float scaleX = getScale(data.getPages().get(0).getWidth(),  currentCrop.getScaleX(), workbenchScalingFactor,
				contentPageWidth);
		float scaleY = getScale(data.getPages().get(0).getHeight(), currentCrop.getScaleY(), workbenchScalingFactor ,
				contentPageHeight);
		
		// position
		float translateX = getTranslateX(data.getViewPort().getX(), currentCrop.getX(), workbenchScalingFactor);
		float translateY = getTranslateY(data.getViewPort().getY(), currentCrop.getY(), screenHeight, contentPageHeight, 
				scaleY, workbenchScalingFactor);				
		
		// rotation 
		// rotate page from the top left corner (like Konva does)
		float rotateCenterX = translateX;
		float rotateCenterY = getTranslateY(data.getViewPort().getY(), currentCrop.getY(), screenHeight, 0, 
				scaleY, workbenchScalingFactor); // get top left of page as page height is set to 0		
		
		//set matrix position and go back to source
		content.transform(Matrix.getTranslateInstance(translateX, translateY));
		content.transform(Matrix.getTranslateInstance(-translateX, -translateY));	
		
		// go to top left position of page, rotate the whole page around that point,
		// and go back to where we came from
		content.transform(Matrix.getTranslateInstance(rotateCenterX, rotateCenterY));
		content.transform(Matrix.getRotateInstance(Math.toRadians(- currentCrop.getRotation()), 0, 0));
		content.transform(Matrix.getTranslateInstance(-rotateCenterX, -rotateCenterY));
		
		//scale page
		content.transform(Matrix.getTranslateInstance(translateX, translateY));		
		content.transform(Matrix.getScaleInstance(scaleX, scaleY));
		content.drawForm(contentPage);

		//content.restoreGraphicsState();

		content.close();

		//target.save("C:\\Users\\bonnj094\\Desktop\\test - pdfbox.pdf");
		target.save("/home/nitsuj/Desktop/test - pdfbox.pdf");
		target.close();
		source.close();
	}

	private float getScale(float previewPageSize, float previewPageScale, float workbenchScalingFactor,
			float documentPageSize) {
		float pageWidth = previewPageSize * previewPageScale * workbenchScalingFactor;

		float scaleX = pageWidth / documentPageSize;

		return scaleX;
	}
	
	// get the y position relative to the viewport
	// also convert Y position from being top-left-based to bottom-left-based
	private float getTranslateY(float viewportY, float pageY, float screenHeight, float pdfPageHeight, 
			float scaleY, float workbenchScaleFactor) {
		float viewportRelativePosY = pageY - viewportY;		
		float viewportRelativePosYScaled = viewportRelativePosY * workbenchScaleFactor;
		
		float pdfPageHeightScaled = pdfPageHeight * scaleY;
		
		float bottomLeftBasedPosY = screenHeight - (viewportRelativePosYScaled + pdfPageHeightScaled);

		return bottomLeftBasedPosY;
	}

	// get x position relative to the viewport
	private float getTranslateX(float viewportX, float pageX, float workbenchScaleFactor) {
		float viewportRelativePosX = pageX - viewportX;
		return viewportRelativePosX * workbenchScaleFactor;
	}

	private float[] extractMatrixValues(List<Number> toExtract) {
		float[] result = new float[toExtract.size()];

		for (int i = 0; i < toExtract.size(); i++)
			result[i] = toExtract.get(i).floatValue();

		return result;
	}

	private float getWorkbenchToDeviceScalingFactor(float screenSize, float viewPortPreviewSize) {
		// get the scale ratio of the preview viewport size to device screen size
		float viewportToScreenScaleFactor = screenSize / viewPortPreviewSize;

		return viewportToScreenScaleFactor;
	}

	private float getPreviewPageToPdfPageScalingFactor(float pagePreviewSize, float pdfSize) {
		// get the scale ratio of the actual document size to the page preview size
		float previewPageToPdfPageScalingFactor = pdfSize / pagePreviewSize;

		return previewPageToPdfPageScalingFactor;
	}

	private PDFormXObject importAsXObject(PDDocument target, PDPage page) throws IOException {
		final InputStream is = page.getContents();
		if (is != null) {
			final PDFormXObject xobject = new PDFormXObject(target);

			OutputStream os = xobject.getStream().createOutputStream();
			try {
				IOUtils.copy(is, os);
			} finally {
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
