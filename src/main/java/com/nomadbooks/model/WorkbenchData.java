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

	public WorkbenchData(ViewPort viewPort, List<BookPage> pages, List<Number> matrix) {
		this.viewPort = viewPort;
		this.pages = pages;
		this.matrix = matrix;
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
	
	
}
