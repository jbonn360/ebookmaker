package com.nomadbooks.model;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

public class BookPage {
	@JsonProperty("image")
	private Object image;
	
	@JsonProperty("width")
	private float width;
	
	@JsonProperty("height")
	private float height;
	
	@JsonProperty("crops")
	private List<CroppedPage> crops;

	public Object getImageData() {
		return image;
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
