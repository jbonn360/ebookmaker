package com.nomadbooks.utils;

public enum SessionParams {
	DEVICE_INFO("device"),
	DOCUMENT_FILE_NAME("documentFileName"),
	IS_NEW_BOOK("isNewBook"),
	PD_DOCUMENT("pdDocument"),
	ANALYTICS_SESSION_ID("sessionId"),
	;
	
	private String value;
	
	private SessionParams(String value) {
		this.value = value;
	}
	
	public String value() {
		return value;
	}
}
