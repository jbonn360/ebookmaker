package com.nomadbooks.model;

public class PdfDocument {
	private byte[] bytearray;
    private String pdftitle;   
    private long fileSize;
    private int pages;
    
	public PdfDocument(byte[] bytearray, String pdftitle, long fileSize, int pages) {
		this.bytearray = bytearray;
		this.pdftitle = pdftitle;
		this.fileSize = fileSize;
		this.pages = pages;
	}
	
	public byte[] getBytearray() {
		return bytearray;
	}
	
	public String getPdftitle() {
		return pdftitle;
	}
	
	public long getFileSize() {
		return fileSize;
	}
	
	public int getPages() {
		return pages;
	}
}
