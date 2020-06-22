package com.nomadbooks.model;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

public class BookPage {
	@JsonProperty("imageData")
	private String imageData;
	
	@JsonProperty("width")
	private float width;
	
	@JsonProperty("height")
	private float height;
	
	@JsonProperty("crops")
	private List<CroppedPage> crops;

	public String getImageData() {
		return imageData;
	}

	public float getWidth() {
		return width;
	}

	public float getHeight() {
		return height;
	}

	public List<CroppedPage> getCrops() {
		return crops;
	}
}
