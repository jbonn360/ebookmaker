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

import com.nomadbooks.model.ImageCacheList;
import com.nomadbooks.model.ImageWrapper;
import com.nomadbooks.model.PdfDocument;
import com.nomadbooks.model.SeeThroughImageWrapper;
import com.nomadbooks.utils.Utils;

@Service
public class DocumentPreviewService {
	// private List<BufferedImage> pageImages;
	// private List<String> pageImages;
	private ImageCacheList documentPagePreviews;

	private String overlaidPagesImage;
	private final Utils utils;

	@Autowired
	public DocumentPreviewService(Utils utils) throws IOException {
		this.utils = utils;

		// pageImages = new ArrayList<BufferedImage>();
		// pageImages = new ArrayList();
		// pageImages = new ImageCacheList();

		overlaidPagesImage = null;
	}

	public List<String> getDocumentPagesImageData(PDDocument pdDocument,/* PdfDocument document, */ short imagePpi, @Nullable Integer pageFrom,
			@Nullable Integer pageTo, boolean isNewBook, boolean createPagePlaceholder) throws IOException {
		//final PDDocument pdDocument = PDDocument.load(document.getBytearray());
		final PDFRenderer renderer = new PDFRenderer(pdDocument);

		// validations
		if (isNewBook && (pageTo != null || pageFrom != null))
			throw new InvalidParameterException("Cannot specify page range for a new book");

		final int from = (pageFrom == null) ? 0 : (pageFrom - 1);
		final int to = (pageTo == null) ? pdDocument.getNumberOfPages() - 1 : pageTo - 1;

		if (to < from)
			throw new InvalidParameterException("'pageTo' value cannot be less than 'pageFrom'");

		if (from < 0 || from > pdDocument.getNumberOfPages())
			throw new InvalidParameterException(
					"Invalid 'pageFrom' value: " + pageFrom + ", total pages is: " + pdDocument.getNumberOfPages());

		if (to < 0 || to > pdDocument.getNumberOfPages())
			throw new InvalidParameterException(
					"Invalid 'pageTo' value: " + pageTo + ", total pages is: " + pdDocument.getNumberOfPages());

		// loading the images
		// final List<String> result = new ArrayList<String>();
		if (documentPagePreviews == null || isNewBook)
			documentPagePreviews = new ImageCacheList(pdDocument.getNumberOfPages());

		try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
			BufferedImage image = null;
			final BufferedImage previewLoadingImage = utils.getPreviewLoadingImage();

			for (int i = from; i <= to; i++) {
				final ImageWrapper curImageData = documentPagePreviews.getImageData(i);

				if (curImageData != null) {
					boolean imageExists = (curImageData.getImage() != null && !curImageData.getImage().isEmpty());
					boolean ppiMatches = (curImageData.getPpi() >= imagePpi);
					boolean placeholderMatches = ((createPagePlaceholder == curImageData.isLoadPlaceholder())
							|| createPagePlaceholder && !curImageData.isLoadPlaceholder());

					// if we have a cached copy of the image that has a ppi greater than or equal to
					// that requested
					if (imageExists && ppiMatches && placeholderMatches)
						continue;
				}

				if (createPagePlaceholder)
					image = utils.placePreviewLoadingImageOnCanvas(imagePpi, pdDocument.getPage(i),
							previewLoadingImage);
				else
					image = renderer.renderImageWithDPI(i, imagePpi);

				ImageIO.write(image, "png", baos);
				documentPagePreviews.setImageData(i, utils.generateImageDataPng(baos), imagePpi, createPagePlaceholder);
				baos.reset();
			}
		} finally {
			//pdDocument.close();
		}

		return documentPagePreviews.getImageDataSegment(from, to);

		// saving the image data in memory so we don't have to redo the processing
		// if (newBook) {
		// pageImages = new ArrayList<BufferedImage>(imagesList); // if this is a new
		// book, overwrite pages data
		// pageImages = result;

		// pageImages = new ImageCacheList(result, imagePpi, createPagePlaceholder);
		// } else {
		// pageImages = utils.replaceSegmentInList(pageImages, imagesList, from); //
		// else just replace the segment
		// pageImages = utils.replaceSegmentInList(pageImages, result, from);

		// pageImages.updateSegment(result, from, imagePpi, createPagePlaceholder);
		// }

		// return result;
	}

	public String createOverlaidPreviewLoadingImage() {
		int width = 0;
		int height = 0;

		BufferedImage curImage = null;
		for (int i = 0; i < documentPagePreviews.getSize(); i++) {
			try {
				curImage = utils.getImageFromBase64(documentPagePreviews.getImage(i));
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

		for (int i = 0; i < documentPagePreviews.getSize(); i++) {
			try {
				currentPageImage = utils.getImageFromBase64(documentPagePreviews.getImage(i));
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
