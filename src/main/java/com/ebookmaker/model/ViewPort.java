package com.ebookmaker.model;

import com.fasterxml.jackson.annotation.JsonProperty;

public class ViewPort {
	@JsonProperty("x")
	private float x;
	
	@JsonProperty("y")
	private float y;
	
	@JsonProperty("width")
	private float width;
	
	@JsonProperty("height")
	private float height;
	
	public ViewPort() {
		
	}
	
	public ViewPort(final float x, final float y, final float height, final float width) {
		this.x = x;
		this.y = y;
		this.height = height;
		this.width = width;		
	}
	
	public float getX() {
		return x;
	}	
	
	public float getY() {
		return y;
	}
	
	public float getWidth() {
		return width;
	}
	
	public float getHeight() {
		return height;
	}
}
