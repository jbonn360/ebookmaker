package com.nomadbooks.model;

public class ImageWrapper {
	private String image;
	private short ppi;
	private int width;
	private int height;
	private boolean isLoadPlaceholder;
	
	public ImageWrapper(String image, short ppi, int width, int height, boolean isLoadPlaceholder) {
		this.image = image;
		this.ppi = ppi;
		this.width = width;
		this.height = height;
		this.isLoadPlaceholder = isLoadPlaceholder;
	}
	
	public String getImage() {
		return image;
	}
	public void setImage(String image) {
		this.image = image;
	}
	public short getPpi() {
		return ppi;
	}
	public void setPpi(short ppi) {
		this.ppi = ppi;
	}
	public boolean isLoadPlaceholder() {
		return isLoadPlaceholder;
	}
	public void setLoadPlaceholder(boolean isLoadPlaceholder) {
		this.isLoadPlaceholder = isLoadPlaceholder;
	}

	public int getWidth() {
		return width;
	}

	public void setWidth(int width) {
		this.width = width;
	}

	public int getHeight() {
		return height;
	}

	public void setHeight(int height) {
		this.height = height;
	}
	
	
	
}
