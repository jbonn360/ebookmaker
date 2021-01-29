package com.nomadbooks.model;

public class ImageWrapper {
	private String imageData;
	private short ppi;
	private boolean isLoadPlaceholder;
	
	public ImageWrapper(String imageData, short ppi, boolean isLoadPlaceholder) {
		this.imageData = imageData;
		this.ppi = ppi;
		this.isLoadPlaceholder = isLoadPlaceholder;
	}
	
	public String getImageData() {
		return imageData;
	}
	public void setImageData(String imageData) {
		this.imageData = imageData;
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
	
	
}
