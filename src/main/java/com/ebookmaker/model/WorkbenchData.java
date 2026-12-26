package com.ebookmaker.model;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

public class WorkbenchData {
	@JsonProperty("viewPort")
	private ViewPort viewPort;

	@JsonProperty("workbenchMode")
	private String workbenchMode;

	@JsonProperty("pages")
	private List<BookPage> pages;

	@JsonProperty("overlaidObjectIndex")
	private int overlaidObjectIndex;

	@JsonProperty("matrix")
	private List<Number> matrix;

	@JsonProperty("screenSize")
	private ScreenSize screenSize;

	public WorkbenchData() {
	}

	public WorkbenchData(final ViewPort viewPort, final String workbenchMode, final List<BookPage> pages, final int overlaidObjectIndex,
			final List<Number> matrix, final ScreenSize screenSize) {
		this.viewPort = viewPort;
		this.workbenchMode = workbenchMode;
		this.pages = pages;
		this.overlaidObjectIndex = overlaidObjectIndex;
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

	public String getWorkbenchMode() {
		return workbenchMode;
	}

	public int getOverlaidObjectIndex() {
		return overlaidObjectIndex;
	}

	public int getNumberOfCropsTaken() {
		int count = 0;
		
		final var pages = getPages().size() - 1; // -1 for the overlaid mode extra page

		if (workbenchMode.toLowerCase().equals(WorkbenchMode.OVERLAID.toLowerCase()))
			count =  pages * getPages().get(overlaidObjectIndex).getCrops().size();
		else
			for (int i = 0; i < getPages().size(); i++)
				if (i != overlaidObjectIndex)
					count += getPages().get(i).getCrops().size();

		return count;
	}
}
