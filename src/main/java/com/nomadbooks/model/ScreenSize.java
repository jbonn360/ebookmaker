package com.nomadbooks.model;

import com.fasterxml.jackson.annotation.JsonProperty;

public class ScreenSize {
	@JsonProperty("width")
	private float width;
	
	@JsonProperty("height")
	private float height;
	
	public float getWidth() {
		return width;
	}

	public float getHeight() {
		return height;
	}
	
	public ScreenSize() {
		
	}

	public ScreenSize(float width, float height) {
		this.width = width;
		this.height = height;
	}
}
