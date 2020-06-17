package com.nomadbooks.model;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

public class WorkbenchData {
	@JsonProperty("viewPort")
	private ViewPort viewPort;
	
	@JsonProperty("pages")
	private List<BookPage> pages;

	public WorkbenchData(ViewPort viewPort, List<BookPage> pages) {
		this.viewPort = viewPort;
		this.pages = pages;
	}

	public ViewPort getViewPort() {
		return viewPort;
	}

	public List<BookPage> getPages() {
		return pages;
	}
	
	
}
