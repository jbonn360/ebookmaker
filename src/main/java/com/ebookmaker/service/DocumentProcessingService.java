package com.ebookmaker.service;

import java.awt.geom.AffineTransform;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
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
import org.springframework.stereotype.Service;

import com.ebookmaker.model.BookPage;
import com.ebookmaker.model.CroppedPage;
import com.ebookmaker.model.ViewPort;
import com.ebookmaker.model.WorkbenchData;
import com.ebookmaker.utils.Utils;

@Service
public class DocumentProcessingService {
	private final Utils utils;
	

	@Autowired
	public DocumentProcessingService(final Utils utils) throws IOException {
		this.utils = utils;
	}

	public byte[] processDocument(final byte[] documentBytes, final WorkbenchData data) throws IOException {
		try (final var source = PDDocument.load(documentBytes)) {
			return processDocument(source, data);
		}
	}

	private byte[] processDocument(final PDDocument source, final WorkbenchData data) throws IOException {
		final List<PDPage> pages = new ArrayList<PDPage>();
		source.getDocumentCatalog().getPages().forEach(pages::add);

		final var screenSize = data.getScreenSize();

		final var byteArrayOutputStream = new ByteArrayOutputStream();
		final var target = new PDDocument();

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
					final var contentPage = importAsXObject(target, curPdfPage);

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
			target.close();
		}

		return byteArrayOutputStream.toByteArray();
	}

	public String getDocumentNameForDownload(final String deviceName, final String fileName) {
		// return utils.getFilenameForDownload(document.getPdftitle(), deviceName);
		return utils.getFilenameForDownload(fileName, deviceName);
	}

	private PDFormXObject importAsXObject(final PDDocument target, final PDPage page) throws IOException {
		final var is = page.getContents();
		if (is != null) {
			final var xobject = new PDFormXObject(target);

			// check if pdf page has a rotation value and rotate it if so
			if (page.getRotation() != 0)
				xobject.setMatrix(buildPdfPageManipulationsMatrix(page));

			final var os = xobject.getStream().createOutputStream();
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
	private AffineTransform buildPdfPageManipulationsMatrix(final PDPage page) {
		final var at = new AffineTransform();

		// apply any pdf page rotation
		final var width = page.getCropBox().getWidth();
		final var height = page.getCropBox().getHeight();
		final var centerX = width / 2;
		final var centerY = height / 2;
		at.translate(centerX, centerY);
		at.rotate(Math.toRadians(-page.getRotation()));
		at.translate(-centerX, -centerY);

		// realign to source on bottom left corner if rotation was done
		final var heightWidthDiffHalf = (height - width) / 2;
		if (page.getRotation() % 360 == 90)
			at.translate(heightWidthDiffHalf, heightWidthDiffHalf);
		else if (page.getRotation() % 360 == 270)
			at.translate(-heightWidthDiffHalf, -heightWidthDiffHalf);

		// cater for any offset cropbox (not at source)
		final var lowerLeftX = page.getCropBox().getLowerLeftX();
		final var lowerLeftY = page.getCropBox().getLowerLeftY();
		at.translate(-lowerLeftX, -lowerLeftY);

		return at;
	}

	private void performTransformations(final ViewPort viewPort, final BookPage page, final CroppedPage currentCrop, final float screenWidth,
			final float screenHeight, final PDPageContentStream contentStream, final float contentPageWidth, final float contentPageHeight)
			throws IOException {
		// the scaling factor to go from workbench viewport size to device screen size
		final var workbenchScalingFactor = getWorkbenchToDeviceScalingFactor(screenWidth, viewPort.getWidth());

		// scale
		final var scaleX = getScale(page.getWidth(), currentCrop.getScaleX(), workbenchScalingFactor, contentPageWidth);
		final var scaleY = getScale(page.getHeight(), currentCrop.getScaleY(), workbenchScalingFactor, contentPageHeight);

		// position
		final var translateX = getTranslateX(viewPort.getX(), currentCrop.getX(), workbenchScalingFactor);
		final var translateY = getTranslateY(viewPort.getY(), currentCrop.getY(), screenHeight, contentPageHeight, scaleY,
				workbenchScalingFactor);

		// rotation
		// rotate page from the top left corner (like Konva does)
		final var rotateCenterX = translateX;
		final var rotateCenterY = getTranslateY(viewPort.getY(), currentCrop.getY(), screenHeight, 0, scaleY,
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

//	private void drawDebugRect(PDPageContentStream contentStream, Color color) throws IOException {
//		contentStream.addRect(-25, 0, 25, 25);
//		contentStream.addRect(0, -25, 25, 25);
//		contentStream.setNonStrokingColor(Color.GRAY);
//		contentStream.fill();
//		contentStream.addRect(-25, -25, 25, 25);
//		contentStream.addRect(0, 0, 25, 25);
//		contentStream.setNonStrokingColor(color);
//		contentStream.fill();
//	}

	private float getScale(final float previewPageSize, final float previewPageScale, final float workbenchScalingFactor,
			final float documentPageSize) {
		final var pageWidth = previewPageSize * previewPageScale * workbenchScalingFactor;
		final var scaleX = pageWidth / documentPageSize;

		return scaleX;
	}

	// get the y position relative to the viewport
	// also convert Y position from being top-left-based to bottom-left-based
	private float getTranslateY(final float viewportY, final float pageY, final float screenHeight, final float pdfPageHeight, final float scaleY,
			final float workbenchScaleFactor) {
		final var viewportRelativePosY = pageY - viewportY;
		final var viewportRelativePosYScaled = viewportRelativePosY * workbenchScaleFactor;

		final var pdfPageHeightScaled = pdfPageHeight * scaleY;

		final var bottomLeftBasedPosY = screenHeight - (viewportRelativePosYScaled + pdfPageHeightScaled);

		return bottomLeftBasedPosY;
	}

	// get x position relative to the viewport
	private float getTranslateX(final float viewportX, final float pageX, final float workbenchScaleFactor) {
		final var viewportRelativePosX = pageX - viewportX;
		return viewportRelativePosX * workbenchScaleFactor;
	}

	private float getWorkbenchToDeviceScalingFactor(final float screenSize, final float viewPortPreviewSize) {
		// get the scale ratio of the preview viewport size to device screen size
		final var viewportToScreenScaleFactor = screenSize / viewPortPreviewSize;

		return viewportToScreenScaleFactor;
	}
}
