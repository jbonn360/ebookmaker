package com.nomadbooks.model;

import com.fasterxml.jackson.annotation.JsonProperty;

public class ViewPort {
	@JsonProperty("north")
	private double north;
	
	@JsonProperty("south")
	private double south;
	
	@JsonProperty("east")
	private double east;
	
	@JsonProperty("west")
	private double west;	
	
	public ViewPort(double north, double south, double east, double west) {
		this.north = north;
		this.south = south;
		this.east = east;
		this.west = west;
	}
	
	public double getNorth() {
		return north;
	}
	public double getSouth() {
		return south;
	}
	public double getEast() {
		return east;
	}
	public double getWest() {
		return west;
	}
	
	
	
}
