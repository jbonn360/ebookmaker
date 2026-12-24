package com.ebookmaker.service;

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

import javax.annotation.PreDestroy;
import javax.imageio.ImageIO;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.rendering.PDFRenderer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Scope;
import org.springframework.context.annotation.ScopedProxyMode;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Service;

import com.ebookmaker.model.ImageCacheList;
import com.ebookmaker.model.ImageWrapper;
import com.ebookmaker.model.SeeThroughImageWrapper;
import com.ebookmaker.utils.Utils;

@Scope(value = "session", proxyMode = ScopedProxyMode.TARGET_CLASS)
@Service
public class DocumentPreviewService {
	private byte[] cachedDocumentBytes;
	private ImageCacheList documentPreviewsCache;	
	
	@Value("${app.workbench.cache-retention-preiod}")
	private int CACHE_RETENTION_PREIOD;

	// was cache updated on this load/reload instance?
	private boolean cacheUpdated = false;
	
	private Timer timer;
	private final Utils utils;

	@Autowired
	public DocumentPreviewService(Utils utils) throws IOException {
		this.utils = utils;
	}

	public synchronized List<String> getDocumentPagesImageData(byte[] documentBytes, short imagePpi,
			@Nullable Integer pageFrom, @Nullable Integer pageTo, boolean isNewBook, boolean createPagePlaceholder)
			throws IOException {
		if (cachedDocumentBytes != documentBytes || isNewBook) {
			clearCache();
			cachedDocumentBytes = documentBytes;
		}
		try (PDDocument document = PDDocument.load(documentBytes)) {
			return renderDocumentPagesImageData(document, imagePpi, pageFrom, pageTo, isNewBook, createPagePlaceholder);
		}
	}

	private List<String> renderDocumentPagesImageData(PDDocument pdDocument, short imagePpi, @Nullable Integer pageFrom,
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
		if (documentPreviewsCache == null || isNewBook)
			documentPreviewsCache = new ImageCacheList(pdDocument.getNumberOfPages(), utils);

		// loading the images
		try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
			BufferedImage image = null;
			final BufferedImage previewLoadingImage = utils.getPreviewLoadingImage();

			for (int i = from; i <= to; i++) {
				final ImageWrapper curImageData = documentPreviewsCache.getImageData(i);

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
				documentPreviewsCache.setImageData(i, utils.generateImageDataPng(baos), imagePpi, image.getWidth(),
						image.getHeight(), createPagePlaceholder);
				cacheUpdated = true;
				baos.reset();
			}
		} finally {
			// pdDocument.close();
		}

		return documentPreviewsCache.getImageDataSegment(from, to);
	}

	// creates the placeholder for the 'overlaid' workbench mode
	public synchronized String createOverlaidPlaceholderImage(byte[] documentBytes) {
		if (cachedDocumentBytes != documentBytes)
			return null;
		
		if (documentPreviewsCache == null || documentPreviewsCache.getSize() < 1)
			return null;

		final int height = documentPreviewsCache.getMostFrequentPageHeight();
		final int width = documentPreviewsCache.getMaxPageWidthScaled(height);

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
	public synchronized String overlayPageImages(byte[] documentBytes) throws IOException {
		if (cachedDocumentBytes != documentBytes || documentPreviewsCache == null)
			return null;
		
		if (!cacheUpdated)
			return documentPreviewsCache.getImagesOverlaid();

		if (documentPreviewsCache == null || documentPreviewsCache.getSize() < 1)
			return null;

		final AlphaComposite acOpaque = AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1f);
		final AlphaComposite acAlmostTransparent = AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.1f);

		BufferedImage currentPageImage = null;
		SeeThroughImageWrapper currentPageImageWrapper = null;

		// getting max width & height
		final int canvasHeight = documentPreviewsCache.getMostFrequentPageHeight();
		final int canvasWidth = documentPreviewsCache.getMaxPageWidthScaled(canvasHeight);

		// setting the canvas size
		BufferedImage overlaid = new BufferedImage(canvasWidth, canvasHeight, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g = overlaid.createGraphics();

		// adding the images
		int scaledWidth = 0;
		for (int i = 0; i < documentPreviewsCache.getSize(); i++) {
			currentPageImage = utils.getImageFromBase64(documentPreviewsCache.getImage(i));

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

		// create a blank white page the size of overlaid
		// and copy overlaid on top of it so we have a white background
		final BufferedImage backgroundImage = new BufferedImage(overlaid.getWidth(), overlaid.getHeight(),
				BufferedImage.TYPE_INT_ARGB);
		g = backgroundImage.createGraphics();
		g.setColor(Color.WHITE);
		g.fillRect(0, 0, backgroundImage.getWidth(), backgroundImage.getHeight());
		g.drawImage(overlaid, 0, 0, null);

		g.dispose();

		try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
			ImageIO.write(backgroundImage, "png", baos);
			documentPreviewsCache.setImagesOverlaid(utils.generateImageDataPng(baos));
		} catch (IOException e) {
			e.printStackTrace();
		}

		scheduleCacheClear(CACHE_RETENTION_PREIOD);
		
		cacheUpdated = false;

		return documentPreviewsCache.getImagesOverlaid();
	}

	private synchronized void scheduleCacheClear(int delayInMins) {
		if (timer != null)
			timer.cancel();
		
		timer = new Timer(true);

		final Timer scheduledTimer = this.timer;
		final TimerTask task = new TimerTask() {
			public void run() {
			synchronized (DocumentPreviewService.this) {
				if (timer == scheduledTimer) clearCache();
			}
			}
		};

		this.timer.schedule(task, delayInMins * 60 * 1000);
	}

	public synchronized void clearCache() {
		if (timer != null) {
			timer.cancel();
			timer = null;
		}
		documentPreviewsCache = null;
		cachedDocumentBytes = null;
		cacheUpdated = false;
	}

	@PreDestroy
	public synchronized void destroySessionObjects() {
		clearCache();
	}
}
