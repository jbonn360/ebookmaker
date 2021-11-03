package com.nomadbooks.model;

public abstract class Device {
	public Integer id;
	public short width;
	public short height;
	public String name;

	public boolean isCustomDevice() {
		return this.getClass().equals(CustomDevice.class);
	}
	
	public abstract String getName();

	public abstract short getWidth();

	public abstract short getHeight();
}
