package com.nomadbooks.utils;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import javax.imageio.ImageIO;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import javax.xml.bind.DatatypeConverter;

import org.apache.commons.io.FilenameUtils;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.lang.NonNull;

import com.nomadbooks.model.ScreenSize;
import com.nomadbooks.model.SeeThroughImageWrapper;

public class Utils {
	
	public boolean getBooleanSessionAttributeValue(String attributeName, HttpSession session) {
		boolean isNewBook = false;
		if(session.getAttribute(attributeName) != null)
			isNewBook = Boolean.parseBoolean(session.getAttribute(attributeName).toString());
		
		return isNewBook;
	}

	public String generateImageDataJpg(@NonNull final ByteArrayOutputStream baos) throws IOException {
		final String formatPart = "data:image/jpg;base64,";
		return formatPart + Base64.getEncoder().encodeToString(baos.toByteArray());
	}

	public String generateImageDataPng(@NonNull final ByteArrayOutputStream baos) throws IOException {
		final String formatPart = "data:image/png;base64,";
		return formatPart + Base64.getEncoder().encodeToString(baos.toByteArray());
	}

	public BufferedImage getImageFromBase64(@NonNull final String imageDataBase64) throws IOException {
		final String imageDataSplit = imageDataBase64.split(",")[1];

		BufferedImage result = null;
		byte[] imageBytes;

		imageBytes = Base64.getDecoder().decode(imageDataSplit);

		try (ByteArrayInputStream bis = new ByteArrayInputStream(imageBytes)) {
			result = ImageIO.read(bis);
		}

		return result;
	}

	public SeeThroughImageWrapper makeWhiteTransparent(BufferedImage imageIn) {
		int[] pixels = imageIn.getRGB(0, 0, imageIn.getWidth(), imageIn.getHeight(), null, 0, imageIn.getWidth());
		int pixelsChanged = 0;

		for (int i = 0; i < pixels.length; i++) {
			int color = pixels[i];

			// converting to 255 based colour values
			int a = (color >> 24) & 255;
			int r = (color >> 16) & 255;
			int g = (color >> 8) & 255;
			int b = (color) & 255;

			// this is pure white
			// if(r == 255 && g == 255 && b == 255)
			// a = 0;

			// the lower these numbers, the more liberal/tolerant we'll be with
			// replacing 'dirty white' pixels (greys)
			//if (r > 200 && g > 200 && b > 200) {
			if (r > 170 && g > 170 && b > 170) {
				a = 0;
				pixelsChanged++;
			}

			// converting back
			pixels[i] = (a << 24) | (r << 16) | (g << 8) | (b);
		}

		BufferedImage imageOut = new BufferedImage(imageIn.getWidth(), imageIn.getHeight(),
				BufferedImage.TYPE_INT_ARGB);
		imageOut.setRGB(0, 0, imageIn.getWidth(), imageIn.getHeight(), pixels, 0, imageIn.getWidth());

		return new SeeThroughImageWrapper(imageOut, pixels.length, pixelsChanged);
	}

	public Map<String, ScreenSize> getDeviceScreenSizeList() {
		Map<String, ScreenSize> devices = new HashMap<String, ScreenSize>();

		devices.put("kindlepw2018", new ScreenSize(1072, 1448));
		devices.put("kindle2019", new ScreenSize(600, 800));

		return devices;
	}

	public String getDeviceFullName(String deviceId) {
		switch (deviceId) {
		case "kindlepw2018": {
			return "Kindle PW 2018";
		}
		case "kindle2019": {
			return "Kindle 2019";
		}
		}

		return null;
	}

	public String generateUuidFileName(String fileName) {
		final String uniqueId = UUID.randomUUID().toString();
		final String extension = FilenameUtils.getExtension(fileName);

		final String newFileName = String.format("%s.%s", uniqueId, extension);

		return newFileName;
	}

	public String getFilenameForDownload(String originalFileName, String deviceName) {
		final String nameNoExt = FilenameUtils.removeExtension(originalFileName);
		final String extension = FilenameUtils.getExtension(originalFileName);
		final String toAppend = "(" + deviceName + ")";

		String downloadFileName = String.format("%s %s.%s", nameNoExt, toAppend, extension);

		// check if adding device name to the file name would make it longer
		// than the OS max file name
		// 255 chars is the baseline max file length for most OS's
		if (downloadFileName.length() > 255)
			downloadFileName = originalFileName;

		return downloadFileName;
	}
	
	public BufferedImage placePreviewLoadingImageOnCanvas(short imagePpi, PDPage pdfPage, BufferedImage previewLoadingImg) {
		// 72 pdf units = 1 inch
		final float scale = imagePpi / 72f;

		//final PDPage curPage = pdDocument.getPage(i);

		int widthPx = -1;
		int heightPx = -1;

		// switch the measurements if 90 or 270 angle
		if (pdfPage.getRotation() % 360 == 90 || pdfPage.getRotation() % 360 == 270) {
			widthPx = (int) Math.floor(pdfPage.getCropBox().getHeight() * scale);
			heightPx = (int) Math.floor(pdfPage.getCropBox().getWidth() * scale);
		} else {
			widthPx = (int) Math.floor(pdfPage.getCropBox().getWidth() * scale);
			heightPx = (int) Math.floor(pdfPage.getCropBox().getHeight() * scale);
		}

		return createPagePreviewLoadingImage(widthPx, heightPx, previewLoadingImg);
	}
	
	public BufferedImage getPreviewLoadingImage() {
		final Resource resource = new ClassPathResource("static/img/workbench/preview-loading.png");
		BufferedImage previewLoadingImg = null;
		
		try {			
			previewLoadingImg = ImageIO.read(resource.getInputStream());
		} catch (IOException e) {
			e.printStackTrace();
		}
		
		return previewLoadingImg;
	}

	public BufferedImage createPagePreviewLoadingImage(int width, int height, BufferedImage previewLoadingImg) {
		final BufferedImage result = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);	
		
		final int divideBy = 3;
		int previewImgWidth = 0;
		int previewImgHeight = 0;
		
		if(width < height) {
			previewImgWidth = width / divideBy;
			previewImgHeight = width / divideBy;
		}else {
			previewImgWidth = height / divideBy;
			previewImgHeight = height / divideBy;
		}			
		
		int previewImgX = (width / 2) - (previewImgWidth / 2);
		int previewImgY = (height / 2) - (previewImgHeight / 2);

		Graphics2D graphics = result.createGraphics();
		graphics.setPaint(new Color(255, 255, 255));
		graphics.fillRect(0, 0, width, height);
		graphics.drawImage(previewLoadingImg, previewImgX, previewImgY, previewImgWidth, previewImgHeight, null);

		return result;
	}
	
	public void reopenDocument(PDDocument document) throws IOException {
		ByteArrayOutputStream out = new ByteArrayOutputStream();
		document.save(out);
		document.close();
		ByteArrayInputStream in = new ByteArrayInputStream(out.toByteArray());
		document = PDDocument.load(in);
	}
	
	public BufferedImage resize(BufferedImage img, int newW, int newH) { 
	    //Image tmp = img.getScaledInstance(newW, newH, Image.SCALE_FAST);
		//Image tmp = img.getScaledInstance(newW, newH, Image.SCALE_SMOOTH);
		final Image image = img.getScaledInstance(newW, newH, Image.SCALE_DEFAULT);
	    final BufferedImage result = new BufferedImage(newW, newH, BufferedImage.TYPE_INT_ARGB);

	    Graphics2D g2d = result.createGraphics();
	    g2d.drawImage(image, 0, 0, null);
	    g2d.dispose();

	    return result;
	} 
	
	//(maxHeight / currentPageImage.getHeight()) * currentPageImage.getWidth();
	public int getScaledValue(int curValue, int curValueAdj, int newValueAdj) {
		final float scaleFactor = (float) newValueAdj / (float) curValueAdj;
		
		return (int)(scaleFactor * curValue);
	}
	
	public String getClientIp(HttpServletRequest request) {
		String remoteAddr = "";

        if (request != null) {
            remoteAddr = request.getHeader("X-FORWARDED-FOR");
            if (remoteAddr == null || "".equals(remoteAddr)) {
                remoteAddr = request.getRemoteAddr();
            }
        }
        
        return remoteAddr;
	}
	
	public String getMD5Hash(String value) throws NoSuchAlgorithmException {
		MessageDigest md = MessageDigest.getInstance("MD5");
		byte[] digestBytes =md.digest(value.toLowerCase().getBytes(StandardCharsets.UTF_8));
		
		//return new String(digestBytes, StandardCharsets.UTF_8);
		//return Base64.getEncoder().encodeToString(digestBytes);
		return DatatypeConverter.printHexBinary(digestBytes);
	}
}
