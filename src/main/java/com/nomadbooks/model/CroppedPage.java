package com.nomadbooks.model;

import com.fasterxml.jackson.annotation.JsonProperty;

public class CroppedPage {
	
	@JsonProperty("x")
	private double x;
	
	@JsonProperty("y")
	private double y;
	
	@JsonProperty("rotation")
	private double rotation;
	
	@JsonProperty("scaleX")
	private double scaleX;
	
	@JsonProperty("scaleY")
	private double scaleY;
	
	public CroppedPage(double x, double y, double rotation, double scaleX, double scaleY) {
		this.x = x;
		this.y = y;
		this.rotation = rotation;
		this.scaleX = scaleX;
		this.scaleY = scaleY;
	}
	
	public double getX() {
		return x;
	}
	public double getY() {
		return y;
	}
	public double getRotation() {
		return rotation;
	}
	public double getScaleX() {
		return scaleX;
	}
	public double getScaleY() {
		return scaleY;
	}
}
