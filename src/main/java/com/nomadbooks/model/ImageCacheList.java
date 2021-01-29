package com.nomadbooks.model;

import java.security.InvalidParameterException;
import java.util.ArrayList;
import java.util.List;

public class ImageCacheList {
	private List<ImageWrapper> images;
	
	public ImageCacheList() {
		images = new ArrayList<ImageWrapper>();
	}

	public ImageCacheList(List<String> imageData, short ppi, boolean areLoadPlaceholders) {
		images = new ArrayList<ImageWrapper>();
		imageData.forEach(image -> images.add(new ImageWrapper(image, ppi, areLoadPlaceholders)));
	}
	
	public void updateSegment(List<String> segment, int startIndex, short ppi, boolean areLoadPlaceholders) {
		if (images == null || images.isEmpty())
			throw new NullPointerException("List is null or empty.");

		if (startIndex > images.size() + 1)
			throw new InvalidParameterException("Can't add stuff with first index greater than the original list.");
		
		// inserting the new image data
		for(int i = 0; i < segment.size(); i++) 
			images.set(startIndex + i, new ImageWrapper(segment.get(i), ppi, areLoadPlaceholders));
	}
	
	public String getImageData(int index) {
		return images.get(index).getImageData();
	}
	
	public int getSize() {
		return images.size();
	}
}
