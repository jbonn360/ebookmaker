package com.nomadbooks.model;

public class ImageWrapper {
	private String image;
	private short ppi;
	private boolean isLoadPlaceholder;
	
	public ImageWrapper(String image, short ppi, boolean isLoadPlaceholder) {
		this.image = image;
		this.ppi = ppi;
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
	
	
}
