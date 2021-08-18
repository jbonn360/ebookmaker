package com.nomadbooks.utils;

public enum SessionParams {
	PDF_DOCUMENT("pdfDocument"),
	DEVICE_INFO("device"),	
	IS_NEW_BOOK("isNewBook"),
	ANALYTICS_SESSION_ID("sessionId"),	
	WORKBENCH_PROGRESS("wbProgress"),
	;
	
	private String value;
	
	private SessionParams(String value) {
		this.value = value;
	}
	
	public String value() {
		return value;
	}
}
