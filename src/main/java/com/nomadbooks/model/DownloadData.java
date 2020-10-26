package com.nomadbooks.model;

import java.sql.Timestamp;

import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;

public class DownloadData {
	@Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Integer id;
	
	private WorkbenchMode workbenchMode;
	
	private Timestamp time;
	
	private int cropsTaken;
}
