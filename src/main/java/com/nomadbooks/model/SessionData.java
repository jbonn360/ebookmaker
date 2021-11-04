package com.nomadbooks.model;

import java.sql.Timestamp;
import java.util.List;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.Table;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;

@Entity
@Table(name = "session_data")
public class SessionData {
	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Integer id;

	@ManyToOne
	@JoinColumn(name = "device_standard_id", nullable = true)
	private StandardDevice standardDevice;
	
	@ManyToOne
	@JoinColumn(name = "device_custom_id", nullable = true)
	private CustomDevice customDevice;

	@Min(1)
	private int bookPages;

	@Min(1)
	private long bookFileSize;

	@NotNull
	private Timestamp uploadStartTime;

	private Timestamp workbenchOpenTime;

	@OneToMany
	private List<DownloadData> downloadData;

	@ManyToOne
	@JoinColumn(name = "session_id", nullable = false)
	private Session parentSession;

	public SessionData() {

	}

	public SessionData(Device device, int bookPages, long bookFileSize, Timestamp uploadStartTime,
			Session parentSession) {
		if(device.isCustomDevice())
			this.customDevice = (CustomDevice) device;
		else
			this.standardDevice = (StandardDevice) device;
		
		this.bookPages = bookPages;
		this.bookFileSize = bookFileSize;
		this.uploadStartTime = uploadStartTime;
		this.parentSession = parentSession;
	}

	public Timestamp getWorkbenchOpenTime() {
		return workbenchOpenTime;
	}

	public void setWorkbenchOpenTime(Timestamp workbenchOpenTime) {
		this.workbenchOpenTime = workbenchOpenTime;
	}

	public List<DownloadData> getDownloadData() {
		return downloadData;
	}

	public void setDownloadData(List<DownloadData> downloadData) {
		this.downloadData = downloadData;
	}

	public Integer getId() {
		return id;
	}

	public Device getDevice() {
		return standardDevice;
	}

	public int getBookPages() {
		return bookPages;
	}

	public long getBookSize() {
		return bookFileSize;
	}

	public Timestamp getUploadStartTime() {
		return uploadStartTime;
	}

	public Session getParentSession() {
		return parentSession;
	}
}
