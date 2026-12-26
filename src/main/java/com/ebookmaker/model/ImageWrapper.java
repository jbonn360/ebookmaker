package com.ebookmaker.model;

public class ImageWrapper {
	private String image;
	private short ppi;
	private int width;
	private int height;
	private boolean isLoadPlaceholder;
	
	public ImageWrapper(final String image, final short ppi, final int width, final int height, final boolean isLoadPlaceholder) {
		this.image = image;
		this.ppi = ppi;
		this.width = width;
		this.height = height;
		this.isLoadPlaceholder = isLoadPlaceholder;
	}
	
	public String getImage() {
		return image;
	}
	public void setImage(final String image) {
		this.image = image;
	}
	public short getPpi() {
		return ppi;
	}
	public void setPpi(final short ppi) {
		this.ppi = ppi;
	}
	public boolean isLoadPlaceholder() {
		return isLoadPlaceholder;
	}
	public void setLoadPlaceholder(final boolean isLoadPlaceholder) {
		this.isLoadPlaceholder = isLoadPlaceholder;
	}

	public int getWidth() {
		return width;
	}

	public void setWidth(final int width) {
		this.width = width;
	}

	public int getHeight() {
		return height;
	}

	public void setHeight(final int height) {
		this.height = height;
	}
	
	
	
}
