package com.ebookmaker.model;

import java.sql.Timestamp;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.ManyToOne;

@Entity
public class DownloadData {
	@Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
	
	@ManyToOne
	private WorkbenchMode workbenchMode;
	
	@ManyToOne
	private SessionData sessionData;
	
	private Timestamp time;
	
	private int cropsTaken;

	public DownloadData(final WorkbenchMode workbenchMode, final SessionData sessionData, final Timestamp time, final int cropsTaken) {
		this.workbenchMode = workbenchMode;
		this.sessionData = sessionData;
		this.time = time;
		this.cropsTaken = cropsTaken;
	}

	public WorkbenchMode getWorkbenchMode() {
		return workbenchMode;
	}

	public Timestamp getTime() {
		return time;
	}

	public int getCropsTaken() {
		return cropsTaken;
	}
}
