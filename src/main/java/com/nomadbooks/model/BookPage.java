package com.nomadbooks.model;

import java.util.List;

import org.springframework.lang.Nullable;

import com.fasterxml.jackson.annotation.JsonProperty;

public class BookPage {
	@Nullable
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
