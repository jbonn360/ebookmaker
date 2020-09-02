package com.nomadbooks.model;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

public class WorkbenchData {
	@JsonProperty("viewPort")
	private ViewPort viewPort;
	
	@JsonProperty("pages")
	private List<BookPage> pages;
	
	@JsonProperty("matrix")
	private List<Number> matrix;
	
	@JsonProperty("screenSize")
	private ScreenSize screenSize;

	public WorkbenchData() { }
	
	public WorkbenchData(ViewPort viewPort, List<BookPage> pages, List<Number> matrix, ScreenSize screenSize) {
		this.viewPort = viewPort;
		this.pages = pages;
		this.matrix = matrix;
		this.screenSize = screenSize;
	}

	public ViewPort getViewPort() {
		return viewPort;
	}

	public List<BookPage> getPages() {
		return pages;
	}
	
	public List<Number> getMatrix() {
		return matrix;
	}

	public ScreenSize getScreenSize() {
		return screenSize;
	}
}
