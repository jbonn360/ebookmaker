package com.nomadbooks.model;

public abstract class Device {
	public Integer id;
	public short width;
	public short height;
	public String name;

	public boolean isCustomDevice() {
		return this.getClass().equals(CustomDevice.class);
	}
	
	public String getName() {
		return name;
	}

	public short getWidth() {
		return width;
	}

	public short getHeight() {
		return height;
	}
}
