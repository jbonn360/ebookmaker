package com.nomadbooks.service;

import java.awt.Color;
import java.awt.geom.AffineTransform;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.List;

import org.apache.pdfbox.io.IOUtils;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.PDResources;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.graphics.form.PDFormXObject;
import org.apache.pdfbox.util.Matrix;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.context.annotation.ScopedProxyMode;
import org.springframework.stereotype.Service;

import com.nomadbooks.model.BookPage;
import com.nomadbooks.model.CroppedPage;
import com.nomadbooks.model.PdfDocument;
import com.nomadbooks.model.ScreenSize;
import com.nomadbooks.model.ViewPort;
import com.nomadbooks.model.WorkbenchData;
import com.nomadbooks.utils.Utils;

@Scope(value = "session", proxyMode = ScopedProxyMode.TARGET_CLASS)
@Service
public class DocumentProcessingService {
	//private PdfDocument document;
	private byte[] documentBytes;
	private PDDocument document;
	private final Utils utils;

	@Autowired
	public DocumentProcessingService(Utils utils) throws IOException {
		this.utils = utils;
	}

	public void loadDocument(byte[] documentBytes) throws IOException {
		//this.document = document;
		this.documentBytes = documentBytes;
		this.document = PDDocument.load(documentBytes);
	}

	public PDDocument getDocument() throws IOException {
		if(this.document == null)
			return null;
		
		if(this.document.getDocument().isClosed())
			loadDocument(documentBytes);
		
		return this.document;
	}

	public byte[] processDocument(WorkbenchData data) throws IOException {
		final PDDocument source = getDocument();

		final List<PDPage> pages = new ArrayList<PDPage>();
		source.getDocumentCatalog().getPages().forEach(pages::add);

		final ScreenSize screenSize = data.getScreenSize();

		final ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
		final PDDocument target = new PDDocument();

		PDPageContentStream contentStream = null;

		// set the white 'background' page size equal to device screen size
		PDPage backgroundPage = null;
		PDPage curPdfPage = null;

		List<CroppedPage> currentCrops = data.getPages().get(data.getOverlaidObjectIndex()).getCrops();

		try {
			for (int i = 0; i < pages.size(); i++) {
				curPdfPage = pages.get(i);

				if (!data.getWorkbenchMode().equals("Overlaid"))
					currentCrops = data.getPages().get(i).getCrops();

				for (int j = 0; j < currentCrops.size(); j++) {
					backgroundPage = new PDPage(new PDRectangle(screenSize.getWidth(), screenSize.getHeight()));
					backgroundPage.setResources(new PDResources());

					target.addPage(backgroundPage);

					// System.out.println("Page " + (i + 1));
					final PDFormXObject contentPage = importAsXObject(target, curPdfPage);

					backgroundPage.getResources().add(contentPage, "X");

					contentStream = new PDPageContentStream(target, backgroundPage,
							PDPageContentStream.AppendMode.PREPEND, false, false);

					// the width of the current page housing the page contents
					float contentPageWidth = 0;
					float contentPageHeight = 0;

					// switch the measurements if 90 or 270 angle
					if (curPdfPage.getRotation() % 360 == 90 || curPdfPage.getRotation() % 360 == 270) {
						contentPageWidth = contentPage.getBBox().getHeight();
						contentPageHeight = contentPage.getBBox().getWidth();
					} else {
						contentPageWidth = contentPage.getBBox().getWidth();
						contentPageHeight = contentPage.getBBox().getHeight();
					}

					performTransformations(data.getViewPort(), data.getPages().get(i), currentCrops.get(j),
							screenSize.getWidth(), screenSize.getHeight(), contentStream, contentPageWidth,
							contentPageHeight);

					contentStream.drawForm(contentPage);
					contentStream.close();
				}
			}
			target.save(byteArrayOutputStream);
		} finally {
			source.close();
			target.close();
		}

		return byteArrayOutputStream.toByteArray();
	}

	public String getDocumentNameForDownload(final String deviceId, final String fileName) {
		String deviceName = null;

		if (deviceId != null) {
			final String deviceFullName = utils.getDeviceFullName(deviceId);

			if (deviceFullName == null) {
				// either a custom size or invalid, injected name
				// but we already checked for the latter and stopped it so its custom
				deviceName = deviceId;
			} else
				deviceName = deviceFullName;
		}

		// return utils.getFilenameForDownload(document.getPdftitle(), deviceName);
		return utils.getFilenameForDownload(fileName, deviceName);
	}

	private PDFormXObject importAsXObject(PDDocument target, PDPage page) throws IOException {
		final InputStream is = page.getContents();
		if (is != null) {
			final PDFormXObject xobject = new PDFormXObject(target);

			// check if pdf page has a rotation value and rotate it if so
			if (page.getRotation() != 0)
				xobject.setMatrix(buildPdfPageManipulationsMatrix(page));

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

	// builds a matrix reflecting any pdf page manipulations present in the document
	private AffineTransform buildPdfPageManipulationsMatrix(PDPage page) {
		final AffineTransform at = new AffineTransform();

		// apply any pdf page rotation
		float width = page.getCropBox().getWidth();
		float height = page.getCropBox().getHeight();
		float centerX = width / 2;
		float centerY = height / 2;
		at.translate(centerX, centerY);
		at.rotate(Math.toRadians(-page.getRotation()));
		at.translate(-centerX, -centerY);

		// realign to source on bottom left corner if rotation was done
		float heightWidthDiffHalf = (height - width) / 2;
		if (page.getRotation() % 360 == 90)
			at.translate(heightWidthDiffHalf, heightWidthDiffHalf);
		else if (page.getRotation() % 360 == 270)
			at.translate(-heightWidthDiffHalf, -heightWidthDiffHalf);

		// cater for any offset cropbox (not at source)
		float lowerLeftX = page.getCropBox().getLowerLeftX();
		float lowerLeftY = page.getCropBox().getLowerLeftY();
		at.translate(-lowerLeftX, -lowerLeftY);

		return at;
	}

	private void performTransformations(ViewPort viewPort, BookPage page, CroppedPage currentCrop, float screenWidth,
			float screenHeight, PDPageContentStream contentStream, float contentPageWidth, float contentPageHeight)
			throws IOException {
		// the scaling factor to go from workbench viewport size to device screen size
		float workbenchScalingFactor = getWorkbenchToDeviceScalingFactor(screenWidth, viewPort.getWidth());

		// scale
		float scaleX = getScale(page.getWidth(), currentCrop.getScaleX(), workbenchScalingFactor, contentPageWidth);
		float scaleY = getScale(page.getHeight(), currentCrop.getScaleY(), workbenchScalingFactor, contentPageHeight);

		// position
		float translateX = getTranslateX(viewPort.getX(), currentCrop.getX(), workbenchScalingFactor);
		float translateY = getTranslateY(viewPort.getY(), currentCrop.getY(), screenHeight, contentPageHeight, scaleY,
				workbenchScalingFactor);

		// rotation
		// rotate page from the top left corner (like Konva does)
		float rotateCenterX = translateX;
		float rotateCenterY = getTranslateY(viewPort.getY(), currentCrop.getY(), screenHeight, 0, scaleY,
				workbenchScalingFactor); // get top left of page as page height is set to 0

		// --------------------------------------------------------------------------------

		// set matrix position and go back to source
		contentStream.transform(Matrix.getTranslateInstance(translateX, translateY));
		contentStream.transform(Matrix.getTranslateInstance(-translateX, -translateY));

		// go to top left position of page, rotate the whole page around that point,
		// and go back to where we came from
		contentStream.transform(Matrix.getTranslateInstance(rotateCenterX, rotateCenterY));
		contentStream.transform(Matrix.getRotateInstance(Math.toRadians(-currentCrop.getRotation()), 0, 0));
		contentStream.transform(Matrix.getTranslateInstance(-rotateCenterX, -rotateCenterY));

		// scale page
		contentStream.transform(Matrix.getTranslateInstance(translateX, translateY));
		contentStream.transform(Matrix.getScaleInstance(scaleX, scaleY));
	}

	private void drawDebugRect(PDPageContentStream contentStream, Color color) throws IOException {
		contentStream.addRect(-25, 0, 25, 25);
		contentStream.addRect(0, -25, 25, 25);
		contentStream.setNonStrokingColor(Color.GRAY);
		contentStream.fill();
		contentStream.addRect(-25, -25, 25, 25);
		contentStream.addRect(0, 0, 25, 25);
		contentStream.setNonStrokingColor(color);
		contentStream.fill();
	}

	private float getScale(float previewPageSize, float previewPageScale, float workbenchScalingFactor,
			float documentPageSize) {
		float pageWidth = previewPageSize * previewPageScale * workbenchScalingFactor;
		float scaleX = pageWidth / documentPageSize;

		return scaleX;
	}

	// get the y position relative to the viewport
	// also convert Y position from being top-left-based to bottom-left-based
	private float getTranslateY(float viewportY, float pageY, float screenHeight, float pdfPageHeight, float scaleY,
			float workbenchScaleFactor) {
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

	private float getWorkbenchToDeviceScalingFactor(float screenSize, float viewPortPreviewSize) {
		// get the scale ratio of the preview viewport size to device screen size
		float viewportToScreenScaleFactor = screenSize / viewPortPreviewSize;

		return viewportToScreenScaleFactor;
	}
}
