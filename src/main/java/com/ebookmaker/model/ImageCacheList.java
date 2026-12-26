package com.ebookmaker.model;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map.Entry;

import com.ebookmaker.utils.Utils;

public class ImageCacheList {
	private List<ImageWrapper> images;
	private Utils utils;	
	private String imagesOverlaid;

	public ImageCacheList(final int size, final Utils utils) {
		initImageList(size);
		this.utils = utils;
	}

	public void setImageData(final int index, final String image, final short ppi, final int width, final int height, final boolean isLoadPlaceholder) {
		images.set(index, new ImageWrapper(image, ppi, width, height, isLoadPlaceholder));
	}

	public List<String> getImageDataList() {
		final List<String> result = new ArrayList<String>(images.size());

		images.forEach(image -> result.add(image.getImage()));

		return result;
	}

	public List<String> getImageDataSegment(final int from, final int to) {
		final List<String> result = new ArrayList<String>(to - from + 1);

		for (int i = from; i <= to; i++)
			result.add(images.get(i).getImage());

		return result;
	}

	public String getImage(final int index) {
		return getImageData(index).getImage();
	}

	public ImageWrapper getImageData(final int index) {
		return (index >= images.size() ? null : images.get(index));
	}

	public int getSize() {
		return images.size();
	}

	public void initImageList(final int size) {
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

		final var entrySet = hashMap.entrySet();
		for (final Entry<Integer, Integer> entry : entrySet) {
			if (entry.getValue() > hashMap.get(mostPopular))
				mostPopular = entry.getKey();
		}

		return mostPopular;
	}

	public int getMaxPageWidthScaled(final int targetHeight) {
		int result = -1;
		int curWidth = -1;

		for (final ImageWrapper image : images) {
			curWidth = utils.getScaledValue(image.getWidth(), image.getHeight(), targetHeight);
			if (curWidth > result)
				result = curWidth;
		}

		return result;
	}

	public int getMaxWidth() {
		int result = -1;

		for (final ImageWrapper image : images) {
			if (image.getWidth() > result)
				result = image.getWidth();
		}

		return result;
	}

	public int getMaxHeight() {
		int result = -1;

		for (final ImageWrapper image : images) {
			if (image.getHeight() > result)
				result = image.getHeight();
		}

		return result;
	}

	public void clear() {
		images.clear();
	}

	public String getImagesOverlaid() {
		return imagesOverlaid;
	}

	public void setImagesOverlaid(final String imagesOverlaid) {
		this.imagesOverlaid = imagesOverlaid;
	}
	
	
}
