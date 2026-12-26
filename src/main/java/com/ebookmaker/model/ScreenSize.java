package com.ebookmaker.model;

import com.fasterxml.jackson.annotation.JsonProperty;

public class ScreenSize {
	@JsonProperty("width")
	private short width;
	
	@JsonProperty("height")
	private short height;
	
	public short getWidth() {
		return width;
	}

	public short getHeight() {
		return height;
	}
	
	public ScreenSize() {
		
	}

	public ScreenSize(final short width, final short height) {
		this.width = width;
		this.height = height;
	}
}
