package com.ebookmaker.model;

public class PdfDocument {
	private byte[] bytearray;
    private String fileName;   
    private long fileSize;
    private int pages;
    
	public PdfDocument(byte[] bytearray, String fileName, long fileSize, int pages) {
		this.bytearray = bytearray;
		this.fileName = fileName;
		this.fileSize = fileSize;
		this.pages = pages;
	}
	
	public byte[] getBytearray() {
		return bytearray;
	}
	
	public String getFileName() {
		return fileName;
	}
	
	public long getFileSize() {
		return fileSize;
	}
	
	public int getPages() {
		return pages;
	}
}
