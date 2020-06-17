package com.nomadbooks.model;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

public class BookPage {
	@JsonProperty("imageData")
	private String imageData;
	
	@JsonProperty("width")
	private double width;
	
	@JsonProperty("height")
	private double height;
	
	@JsonProperty("crops")
	private List<CroppedPage> crops;

	public String getImageData() {
		return imageData;
	}

	public double getWidth() {
		return width;
	}

	public double getHeight() {
		return height;
	}

	public List<CroppedPage> getCrops() {
		return crops;
	}
}
