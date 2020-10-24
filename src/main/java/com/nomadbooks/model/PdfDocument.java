package com.nomadbooks.model;

public class PdfDocument {
	private byte[] bytearray;
    private String pdftitle;   
    
	public PdfDocument(byte[] bytearray, String pdftitle) {
		this.bytearray = bytearray;
		this.pdftitle = pdftitle;
	}
	
	public byte[] getBytearray() {
		return bytearray;
	}
	
	public String getPdftitle() {
		return pdftitle;
	}
}
