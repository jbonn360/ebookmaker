package com.ebookmaker.model;

import java.awt.image.BufferedImage;

public class SeeThroughImageWrapper {	
	private final BufferedImage image;
	private final int totalPixels;
	private final int pixelsTransparentised;	
	
	public SeeThroughImageWrapper(final BufferedImage image, final int totalPixels, final int pixelsTransparentised) {
		this.image = image;
		this.totalPixels = totalPixels;
		this.pixelsTransparentised = pixelsTransparentised;
	}

	public double getTransparentPixelPercent() {		
		// calculate the percentage of pixels transparentised
		final var transparentPixelPercent = (((double)pixelsTransparentised) / totalPixels) * 100;
		return transparentPixelPercent;
	}

	public int getTotalPixels() {
		return totalPixels;
	}

	public int getPixelsTransparentised() {
		return pixelsTransparentised;
	}

	public BufferedImage getImage() {
		return image;
	}
}
