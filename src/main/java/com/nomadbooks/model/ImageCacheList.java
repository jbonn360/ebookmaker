package com.nomadbooks.model;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map.Entry;
import java.util.Set;

import com.nomadbooks.utils.Utils;

public class ImageCacheList {
	private List<ImageWrapper> images;
	private Utils utils;

	public ImageCacheList(int size, Utils utils) {
		initImageList(size);
		this.utils = utils;
	}

//	public ImageCacheList(List<String> imageData, short ppi, boolean areLoadPlaceholders) {
//		//images = new ArrayList<ImageWrapper>();
//		initImageList(imageData.size());
//		
//		if(imageData.size() > 5000)
//			throw new InvalidParameterException(String.format("Book size limit is 5000 pages. Found %d pages.", imageData.size()));
//		
//		imageData.forEach(image -> images.add(new ImageWrapper(image, ppi, areLoadPlaceholders)));
//	}

//	public void updateSegment(List<String> segment, int startIndex, short ppi, boolean areLoadPlaceholders) {
//		if (images == null || images.isEmpty())
//			throw new NullPointerException("List is null or empty.");
//
//		if (startIndex > images.size() + 1)
//			throw new InvalidParameterException("Can't add stuff with first index greater than the original list.");
//		
//		if(segment.size() > 2000)
//			throw new InvalidParameterException("Segment size limit is 2000. Found: " + segment.size());
//		
//		// inserting the new image data
//		for(int i = 0; i < segment.size(); i++) 
//			setImageData(startIndex + i, segment.get(i), ppi, areLoadPlaceholders);
//	}

	public void setImageData(int index, String image, short ppi, int width, int height, boolean isLoadPlaceholder) {
		images.set(index, new ImageWrapper(image, ppi, width, height, isLoadPlaceholder));
	}

	public List<String> getImageDataList() {
		final List<String> result = new ArrayList<String>(images.size());

		images.forEach(image -> result.add(image.getImage()));

		return result;
	}

	public List<String> getImageDataSegment(int from, int to) {
		final List<String> result = new ArrayList<String>(to - from + 1);

		for (int i = from; i <= to; i++)
			result.add(images.get(i).getImage());

		return result;
	}

	public String getImage(int index) {
		return getImageData(index).getImage();
	}

	public ImageWrapper getImageData(int index) {
		return (index >= images.size() ? null : images.get(index));
	}

	public int getSize() {
		return images.size();
	}

	public void initImageList(int size) {
		images = new ArrayList<ImageWrapper>(size);

		for (int i = 0; i < size; i++)
			images.add(null);
	}

	public int getMostFrequentPageHeight() {
		final HashMap<Integer, Integer> hashMap = new HashMap<>();

		int curValue, curKey = -1;

		for (int i = 0; i < images.size(); i++) {
			curKey = images.get(i).getHeight();
			if (hashMap.containsKey(curKey)) {
				curValue = hashMap.get(curKey);
				hashMap.put(curKey, curValue + 1);
			} else
				hashMap.put(curKey, 1);
		}

		// arbitrary key
		int mostPopular = images.get(0).getHeight();
		
		final Set<Entry<Integer, Integer>> entrySet = hashMap.entrySet();
		for (Entry<Integer, Integer> entry : entrySet) {
			if (entry.getValue() > hashMap.get(mostPopular))
				mostPopular = entry.getKey();
		}

		return mostPopular;
	}

	public int getMaxPageWidthScaled(int targetHeight) {
		int result = -1;
		int curWidth = -1;

		for (ImageWrapper image : images) {
			curWidth = utils.getScaledValue(image.getWidth(), image.getHeight(), targetHeight);
			if (curWidth > result)
				result = curWidth;
		}

		return result;
	}
	
	public int getMaxWidth() {
		int result = -1;

		for (ImageWrapper image : images) {
			if (image.getWidth() > result)
				result = image.getWidth();
		}

		return result;
	}
	
	public int getMaxHeight() {
		int result = -1;

		for (ImageWrapper image : images) {
			if (image.getHeight() > result)
				result = image.getHeight();
		}

		return result;
	}
	
	public void clear() {
		images.clear();
	}
}
