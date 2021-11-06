package com.nomadbooks.model;

import java.sql.Timestamp;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.ManyToOne;

@Entity
public class DownloadData {
	@Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Integer id;
	
	@ManyToOne
	private WorkbenchMode workbenchMode;
	
	private Timestamp time;
	
	private int cropsTaken;

	public DownloadData(WorkbenchMode workbenchMode, Timestamp time, int cropsTaken) {
		this.workbenchMode = workbenchMode;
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
