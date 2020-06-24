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

		// the width of the current page housing the page contents
		float pdfPageWidth = contentPage.getBBox().getWidth();
		float pdfPageHeight = contentPage.getBBox().getHeight();

		// the current cropped version of the book page
		CroppedPage currentCrop = data.getPages().get(0).getCrops().get(0);

		// the scaling factor to go from workbench viewport size to device screen size
		float workbenchScalingFactor = getWorkbenchToDeviceScalingFactor(screenWidth, data.getViewPort().getWidth());

		// the scaling factor to go from page preview size to actual pdf document size
		float previewPageScalingFactor = getPreviewPageToPdfPageScalingFactor(data.getPages().get(0).getWidth(),
				pdfPageWidth);

		// convert Y position from being top left-based to bottom left-based
		// float translateY =
		// getTranslateY(screenHeight, contentPage.getBBox().getHeight(), scalingFactor,
		// workbenchMatrix[5]);
		
		float scaleX = getScale(data.getPages().get(0).getWidth(),  currentCrop.getScaleX(), workbenchScalingFactor,
				pdfPageWidth);
		float scaleY = getScale(data.getPages().get(0).getHeight(), currentCrop.getScaleY(), workbenchScalingFactor ,
				pdfPageHeight);
		
		
		float translateX = getTranslateX(data.getViewPort().getX(), currentCrop.getX(), workbenchScalingFactor);
		float translateY = getTranslateY(data.getViewPort().getY(), currentCrop.getY(), screenHeight, pdfPageHeight, 
				scaleY, workbenchScalingFactor);
		
		// x' = ax + cy + e
		// y' = bx + dy + f
		// 1 = 0 + 0 + 1
		Matrix matrix = new Matrix(scaleX,
				workbenchMatrix[1], // b - shear Y
				workbenchMatrix[2], // c - shear X

				scaleY, // d - scale Y

				translateX, // 1067, // e - pos X
				translateY // f -pos Y
		);

		// matrix.rotate(Math.toRadians(-20));

		content.transform(matrix);
		content.drawForm(contentPage);

		content.restoreGraphicsState();

		content.close();

		// File out = new File("/home/nitsuj/Desktop/test.pdf");
		target.save("C:\\Users\\bonnj094\\Desktop\\test - pdfbox.pdf");
		// target.save("/home/nitsuj/Desktop/test - pdfbox.pdf");
		target.close();
		source.close();
	}

	private float getScale(float previewPageSize, float previewPageScale, float workbenchScalingFactor,
			float documentPageSize) {
		float pageWidth = previewPageSize * previewPageScale * workbenchScalingFactor;

		float scaleX = pageWidth / documentPageSize;

		return scaleX;
	}
	
	private float getTranslateY(float viewportY, float pageY, float screenHeight, float pdfPageHeight, 
			float scaleY, float workbenchScaleFactor) {
		float viewportRelativePosY = pageY - viewportY;		
		float viewportRelativePosYScaled = viewportRelativePosY * workbenchScaleFactor;
		
		float pdfPageHeightScaled = pdfPageHeight * scaleY;
		
		float bottomLeftBasedPosY = screenHeight - (viewportRelativePosYScaled + pdfPageHeightScaled);

		return bottomLeftBasedPosY;
	}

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

			OutputStream os = xobject.getPDStream().createOutputStream();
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
