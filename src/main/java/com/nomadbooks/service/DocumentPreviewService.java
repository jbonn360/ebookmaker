package com.nomadbooks.service;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.security.InvalidParameterException;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import javax.annotation.PreDestroy;
import javax.imageio.ImageIO;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.rendering.PDFRenderer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.context.annotation.ScopedProxyMode;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Service;

import com.nomadbooks.model.ImageCacheList;
import com.nomadbooks.model.ImageWrapper;
import com.nomadbooks.model.SeeThroughImageWrapper;
import com.nomadbooks.utils.Utils;

@Scope(value = "session", proxyMode = ScopedProxyMode.TARGET_CLASS)
@Service
public class DocumentPreviewService {
	private ImageCacheList documentPagePreviews;
	private String overlaidPagesImage;

	// was cache updated on this load/reload instance?
	private boolean cacheUpdatedOnThisLoad = false;
	private Timer timer;
	private final Utils utils;

	@Autowired
	public DocumentPreviewService(Utils utils) throws IOException {
		overlaidPagesImage = null;

		this.utils = utils;
		timer = new Timer();
	}

	public List<String> getDocumentPagesImageData(PDDocument pdDocument, short imagePpi, @Nullable Integer pageFrom,
			@Nullable Integer pageTo, boolean isNewBook, boolean createPagePlaceholder) throws IOException {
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

		// checking if this is a new book
		if (documentPagePreviews == null || isNewBook)
			documentPagePreviews = new ImageCacheList(pdDocument.getNumberOfPages(), utils);

		// loading the images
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
					else
						cacheUpdatedOnThisLoad = true;
				}

				if (createPagePlaceholder)
					image = utils.placePreviewLoadingImageOnCanvas(imagePpi, pdDocument.getPage(i),
							previewLoadingImage);
				else
					image = renderer.renderImageWithDPI(i, imagePpi);

				ImageIO.write(image, "png", baos);
				documentPagePreviews.setImageData(i, utils.generateImageDataPng(baos), imagePpi, image.getWidth(),
						image.getHeight(), createPagePlaceholder);
				baos.reset();
			}
		} finally {
			// pdDocument.close();
		}

		return documentPagePreviews.getImageDataSegment(from, to);
	}

	// creates the placeholder for the 'overlaid' workbench mode
	public String createOverlaidPlaceholderImage() {				
		if (documentPagePreviews == null || documentPagePreviews.getSize() < 1)
			return null;

		final int height = documentPagePreviews.getMostFrequentPageHeight();
		final int width = documentPagePreviews.getMaxPageWidthScaled(height);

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

	// overlays the actual preview images
	public String overlayPageImages() throws IOException {
		if(!cacheUpdatedOnThisLoad)
			return overlaidPagesImage;
		else
			cacheUpdatedOnThisLoad = false;
		
		if (documentPagePreviews == null || documentPagePreviews.getSize() < 1)
			return null;

		final AlphaComposite acOpaque = AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1f);
		final AlphaComposite acAlmostTransparent = AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.1f);

		BufferedImage currentPageImage = null;
		SeeThroughImageWrapper currentPageImageWrapper = null;

		// getting max width & height
		final int canvasHeight = documentPagePreviews.getMostFrequentPageHeight();
		final int canvasWidth = documentPagePreviews.getMaxPageWidthScaled(canvasHeight);

		// setting the canvas size
		BufferedImage overlaid = new BufferedImage(canvasWidth, canvasHeight, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g = overlaid.createGraphics();

		// adding the images
		int scaledWidth = 0;
		for (int i = 0; i < documentPagePreviews.getSize(); i++) {
			currentPageImage = utils.getImageFromBase64(documentPagePreviews.getImage(i));

			// scaledWidth = (maxHeight / currentPageImage.getHeight()) *
			// currentPageImage.getWidth();
			scaledWidth = utils.getScaledValue(currentPageImage.getWidth(), currentPageImage.getHeight(), canvasHeight);

			// if page height is equal to canvas height, we don't need to resize
			if (currentPageImage.getHeight() != overlaid.getHeight())
				currentPageImage = utils.resize(currentPageImage, scaledWidth, canvasHeight);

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
		
		//schedule a cache clear in 15mins
		scheduleCacheClear(1);

		return overlaidPagesImage;
	}
	
	public void scheduleCacheClear(int delayInMins) {
	    this.timer.cancel(); //this will cancel the current task. if there is no active task, nothing happens
	    this.timer = new Timer();

	    TimerTask action = new TimerTask() {
	        public void run() {
	        	clearCache();
	        }
	    };

	    this.timer.schedule(action, delayInMins * 60 * 1000); //this starts the task
	}

	public void clearCache() {
		System.out.println("Clearing cache...");

		// clearing cache to save server memory
		documentPagePreviews.clear();
		overlaidPagesImage = null;
	}

	@PreDestroy
	public void destroySessionObjects() {
		documentPagePreviews = null;
		overlaidPagesImage = null;
		timer.cancel();
		timer.purge();
		timer = null;
	}
}
