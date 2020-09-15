package com.nomadbooks.service;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.security.InvalidParameterException;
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
import org.ghost4j.Ghostscript;
import org.ghost4j.GhostscriptException;
import org.ghost4j.document.DocumentException;
import org.ghost4j.document.PDFDocument;
import org.ghost4j.renderer.RendererException;
import org.ghost4j.renderer.SimpleRenderer;
import org.im4java.core.CompositeCmd;
import org.im4java.core.IMOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Service;

import com.nomadbooks.model.BookPage;
import com.nomadbooks.model.CroppedPage;
import com.nomadbooks.model.ScreenSize;
import com.nomadbooks.model.SeeThroughImageWrapper;
import com.nomadbooks.model.ViewPort;
import com.nomadbooks.model.WorkbenchData;
import com.nomadbooks.utils.Utils;

import magick.ImageInfo;
import magick.MagickException;
import magick.MagickImage;

@Service
public class DocumentProcessingService {
	private Resource document;
	private final Utils utils;
	private List<String> pageImages;
	private String overlaidPagesImage;

	@Autowired
	public DocumentProcessingService(Utils utils) throws IOException {
		this.utils = utils;
		pageImages = new ArrayList<String>();
		overlaidPagesImage = null;
	}

	public List<String> getDocumentPagesImageData(float imagePpi, @Nullable Integer pageFrom, @Nullable Integer pageTo)
			throws IOException {
		final PDDocument pdDocument = PDDocument.load(this.document.getFile());
		final PDFRenderer renderer = new PDFRenderer(pdDocument);

		final List<String> result = new ArrayList<String>();

		final int from = (pageFrom == null) ? 0 : (pageFrom - 1);
		final int to = (pageTo == null) ? pdDocument.getNumberOfPages() : pageTo;

		if (to < from)
			throw new InvalidParameterException("'pageTo' value cannot be less than 'pageFrom'");

		if (from < 0 || from > pdDocument.getNumberOfPages())
			throw new InvalidParameterException(
					"Invalid 'pageFrom' value: " + pageFrom + ", total pages is: " + pdDocument.getNumberOfPages());

		if (to < 0 || to > pdDocument.getNumberOfPages())
			throw new InvalidParameterException(
					"Invalid 'pageTo' value: " + pageTo + ", total pages is: " + pdDocument.getNumberOfPages());

		try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
			BufferedImage image = null;
			for (int i = from; i < to; i++) {
				image = renderer.renderImageWithDPI(i, imagePpi);
				ImageIO.write(image, "png", baos);
				result.add(utils.generateImageDataPng(baos));
				baos.reset();
			}
		} finally {
			pdDocument.close();
		}
		
		//saving the image data in memory so we don't have to redo the processing
		//if(pageFrom == null && pageTo == null) // if this is the initial, low detail request
		//	pageImages = result;			   // for whole document, just replace all contents
		//else
			pageImages = utils.replaceSegmentInList(pageImages, result, from); // else just replace the segment

		return result;
	}

	public String overlayPageImages() throws IOException {
		BufferedImage overlaid = new BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g = overlaid.createGraphics();
		
		final AlphaComposite acOpaque = AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1f);
		final AlphaComposite acAlmostTransparent = AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.1f);
		
		BufferedImage currentPageImage = null;
		SeeThroughImageWrapper currentPageImageWrapper = null;

		for (int i = 0; i < pageImages.size(); i++) {				
			try {
				currentPageImage = utils.getImageFromBase64(pageImages.get(i));
			} catch (IOException e) {
				// log exception
				throw e;
			}
			
			// resize canvas if current width/height are bigger than current max
			if ((currentPageImage.getWidth() > overlaid.getWidth()) || (currentPageImage.getHeight() > overlaid.getHeight())) {
				final int newWidth = Math.max(currentPageImage.getWidth(), overlaid.getWidth());
				final int newHeight = Math.max(currentPageImage.getHeight(), overlaid.getHeight());

				// take a copy of the progress so far
				final BufferedImage oldCanvas = overlaid;

				// set the image to a new image with new width/height
				overlaid = new BufferedImage(newWidth, newHeight, BufferedImage.TYPE_INT_ARGB);

				// recreate the graphics object with new params
				g = overlaid.createGraphics();

				// draw all the progress we had made on the new canvas
				g.drawImage(oldCanvas, 0, 0, null);
			}

			// try to make white page background transparent
			currentPageImageWrapper = utils.makeWhiteTransparent(currentPageImage);	
			
			// if we weren't able to transparentise the white background, 
			// just reduce the opacity of the whole image
			if(currentPageImageWrapper.getTransparentPixelPercent() < 60)
				g.setComposite(acAlmostTransparent);
			else
				g.setComposite(acOpaque);
			
			g.drawImage(currentPageImageWrapper.getImage(), 0, 0, null);	
		}

		// put logic here to create a blank white page the size of overlaid
		// and copy overlaid on top of it so we have a white background
		final BufferedImage backgroundImage = new BufferedImage(overlaid.getWidth(), overlaid.getHeight(),
				BufferedImage.TYPE_INT_ARGB);
		g = backgroundImage.createGraphics();
		g.setColor(Color.WHITE);
		g.fillRect(0, 0, backgroundImage.getWidth(), backgroundImage.getHeight());
		g.drawImage(overlaid, 0, 0, null);

		g.dispose();

		//String result = "";
		try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
			ImageIO.write(backgroundImage, "png", baos);
			overlaidPagesImage = utils.generateImageDataPng(baos);
		}

		return overlaidPagesImage;
		//return result;
	}

	public List<String> getDocumentPagesImageData2() throws IOException {
		/** Typical scaling implementation using JMagick **/
		ImageInfo origInfo;
		try {
			origInfo = new ImageInfo(this.document.getFile().getAbsolutePath());
			MagickImage image = new MagickImage(origInfo); // load image
			image.writeImage(origInfo); // save

		} catch (MagickException | IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} // load image info

		return new ArrayList<String>();
	}

	// https://stackoverflow.com/questions/550129/export-pdf-pages-to-a-series-of-images-in-java
	public List<String> getDocumentPagesImageData3() throws IOException {
		// Info imageInfo = new Info(brandingURL, true);

		IMOperation op = new IMOperation();
		// op.addImage(brandingURL);
		// op.size(imageInfo.getImageWidth(), imageInfo.getImageHeight());
		op.addImage("xc:white", "c://write//test.jpeg");
		op.addImage("c://write//test.jpeg");
		CompositeCmd composite = new CompositeCmd();
		// composite.run(op);

		return new ArrayList<String>();
	}

	public List<String> getDocumentPagesImageDataGhost()
			throws FileNotFoundException, IOException, RendererException, DocumentException {
		File pdfFile = this.document.getFile();
		PDFDocument document = new PDFDocument();
		document.load(pdfFile);

		SimpleRenderer renderer = new SimpleRenderer();
		renderer.setResolution(150);

		List<Image> images = renderer.render(document);

		return new ArrayList<String>();

//		for (int i = 0; i < images.size(); i++) {
//			Image img = images.get(i);
//			ImageIO.write((RenderedImage) img, "jpg", new File(i + ".jpg"));
//		}

	}

	public List<String> getDocumentPagesImageDataGhost2() {
		Ghostscript gs = Ghostscript.getInstance();

		String[] gsArgs = new String[8];
		gsArgs[0] = "-q";
		gsArgs[1] = "-dNOPAUSE";
		gsArgs[2] = "-dBATCH";
		gsArgs[3] = "-sDEVICE=pnggray";
		gsArgs[4] = "-g2550x3300";
		gsArgs[5] = "-dPDFFitPage";
		gsArgs[6] = "-sOutputFile=/home/nitsuj/Desktop/output.png";
		gsArgs[7] = "/home/nitsuj/Code Repository/Java/nomad books/nomad-books/upload-dir/An Enquiry.pdf";

		try {
			gs.initialize(gsArgs);
			gs.exit();
		} catch (GhostscriptException e) {
			System.out.println("ERROR: " + e.getMessage());
		}

		return new ArrayList<String>();
	}

	public byte[] processDocument(WorkbenchData data) throws IOException {
		final PDDocument source = PDDocument.load(document.getInputStream());

		final List<PDPage> pages = new ArrayList<PDPage>();
		source.getDocumentCatalog().getPages().forEach(pages::add);

		final ScreenSize screenSize = data.getScreenSize();

		// set the white 'background' page size equal to device screen size
		PDPage backgroundPage = new PDPage(new PDRectangle(screenSize.getWidth(), screenSize.getHeight()));
		PDDocument target = new PDDocument();
		PDPageContentStream contentStream = null;
		ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();

		List<CroppedPage> currentCrops = data.getPages().get(data.getOverlaidObjectIndex()).getCrops();

		try {
			for (int i = 0; i < pages.size(); i++) {
				if (!data.getWorkbenchMode().equals("Overlaid"))
					currentCrops = data.getPages().get(i).getCrops();

				for (int j = 0; j < currentCrops.size(); j++) {
					backgroundPage = new PDPage(new PDRectangle(screenSize.getWidth(), screenSize.getHeight()));
					backgroundPage.setResources(new PDResources());

					target.addPage(backgroundPage);

					PDFormXObject contentPage = importAsXObject(target, pages.get(i));
					backgroundPage.getResources().add(contentPage, "X");

					contentStream = new PDPageContentStream(target, backgroundPage,
							PDPageContentStream.AppendMode.PREPEND, false, false);

					// the width of the current page housing the page contents
					float contentPageWidth = contentPage.getBBox().getWidth();
					float contentPageHeight = contentPage.getBBox().getHeight();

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

	public String getDocumentNameForDownload(String originalFileName, String deviceId) {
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

		return utils.getFilenameForDownload(originalFileName, deviceName);
	}
}
