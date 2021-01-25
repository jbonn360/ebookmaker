package com.nomadbooks.service;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.security.InvalidParameterException;
import java.util.ArrayList;
import java.util.List;

import javax.imageio.ImageIO;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.rendering.PDFRenderer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Service;

import com.nomadbooks.model.PdfDocument;
import com.nomadbooks.model.SeeThroughImageWrapper;
import com.nomadbooks.utils.Utils;

@Service
public class DocumentPreviewService {
	// private List<BufferedImage> pageImages;
	private List<String> pageImages;

	private String overlaidPagesImage;
	private final Utils utils;

	@Autowired
	public DocumentPreviewService(Utils utils) throws IOException {
		this.utils = utils;

		// pageImages = new ArrayList<BufferedImage>();
		pageImages = new ArrayList();

		overlaidPagesImage = null;
	}

	public List<String> getDocumentPagesImageData(PdfDocument document, float imagePpi, @Nullable Integer pageFrom,
			@Nullable Integer pageTo, boolean newBook, boolean createPagePlaceholder) throws IOException {
		final PDDocument pdDocument = PDDocument.load(document.getBytearray());
		final PDFRenderer renderer = new PDFRenderer(pdDocument);

		// final List<BufferedImage> imagesList = new ArrayList<BufferedImage>();
		final List<String> result = new ArrayList<String>();

		if (newBook && (pageTo != null || pageFrom != null))
			throw new InvalidParameterException("Cannot specify page range for a new book");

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

		BufferedImage previewLoadingImg = null;

		if (createPagePlaceholder)
			previewLoadingImg = utils.getPreviewLoadingImage();

		try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
			BufferedImage image = null;
			for (int i = from; i < to; i++) {
				if (createPagePlaceholder) {
					// 72 pdf units = 1 inch
					final float scale = imagePpi / 72f;

					final PDPage curPage = pdDocument.getPage(i);

					int widthPx = -1;
					int heightPx = -1;

					// switch the measurements if 90 or 270 angle
					if (curPage.getRotation() % 360 == 90 || curPage.getRotation() % 360 == 270) {
						widthPx = (int) Math.floor(curPage.getCropBox().getHeight() * scale);
						heightPx = (int) Math.floor(curPage.getCropBox().getWidth() * scale);
					} else {
						widthPx = (int) Math.floor(curPage.getCropBox().getWidth() * scale);
						heightPx = (int) Math.floor(curPage.getCropBox().getHeight() * scale);
					}

					image = utils.createPagePreviewLoadingImage(widthPx, heightPx, previewLoadingImg);
				} else
					image = renderer.renderImageWithDPI(i, imagePpi);

				ImageIO.write(image, "png", baos);
				result.add(utils.generateImageDataPng(baos));
				baos.reset();
				// imagesList.add(image);
			}
		} finally {
			pdDocument.close();
		}

		// saving the image data in memory so we don't have to redo the processing
		if (newBook) {
			// pageImages = new ArrayList<BufferedImage>(imagesList); // if this is a new
			// book, overwrite pages data
			pageImages = result;
		} else {
			// pageImages = utils.replaceSegmentInList(pageImages, imagesList, from); //
			// else just replace the segment
			pageImages = utils.replaceSegmentInList(pageImages, result, from);
		}

		return result;
	}

	public String createOverlaidPreviewLoadingImage() {
		int width = 0;
		int height = 0;

		BufferedImage curImage = null;
		for (int i = 0; i < pageImages.size(); i++) {
			try {
				curImage = utils.getImageFromBase64(pageImages.get(i));
			} catch (IOException e) {
				e.printStackTrace();
			}
			width = Math.max(width, curImage.getWidth());
			height = Math.max(height, curImage.getHeight());
		}

		final BufferedImage previewLoadingImage = utils.createPagePreviewLoadingImage(width, height,
				utils.getPreviewLoadingImage());

		String result = "";
		try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
			ImageIO.write(previewLoadingImage, "png", baos);
			result = utils.generateImageDataPng(baos);
		} catch (IOException e) {
			e.printStackTrace();
		}

		return result;
	}

	public String overlayPageImages() {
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
				// TODO Auto-generated catch block
				e.printStackTrace();
			}

			// System.out.println(i + ": " + currentPageImage.getWidth());

			// resize canvas if current width/height are bigger than current max
			if ((currentPageImage.getWidth() > overlaid.getWidth())
					|| (currentPageImage.getHeight() > overlaid.getHeight())) {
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
			if (currentPageImageWrapper.getTransparentPixelPercent() < 60)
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

		// String result = "";
		try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
			ImageIO.write(backgroundImage, "png", baos);
			overlaidPagesImage = utils.generateImageDataPng(baos);
		} catch (IOException e) {
			e.printStackTrace();
		}

		return overlaidPagesImage;
		// return result;
	}

}
