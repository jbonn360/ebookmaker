package com.ebookmaker.model;

import com.fasterxml.jackson.annotation.JsonProperty;

public class CroppedPage {
	
	@JsonProperty("x")
	private float x;
	
	@JsonProperty("y")
	private float y;
	
	@JsonProperty("rotation")
	private float rotation;
	
	@JsonProperty("scaleX")
	private float scaleX;
	
	@JsonProperty("scaleY")
	private float scaleY;
	
	public CroppedPage() {
		
	}
	
	public CroppedPage(final float x, final float y, final float rotation, final float scaleX, final float scaleY) {
		this.x = x;
		this.y = y;
		this.rotation = rotation;
		this.scaleX = scaleX;
		this.scaleY = scaleY;
	}
	
	public float getX() {
		return x;
	}
	public float getY() {
		return y;
	}
	public float getRotation() {
		return rotation;
	}
	public float getScaleX() {
		return scaleX;
	}
	public float getScaleY() {
		return scaleY;
	}
}
