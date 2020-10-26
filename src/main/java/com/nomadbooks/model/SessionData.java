package com.nomadbooks.model;

import java.sql.Timestamp;
import java.util.List;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

@Entity
@Table(name = "session_data")
public class SessionData {
	@Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Integer id;
	
	private Device device;
	
	private int bookPages;	
	private double bookSizeKb;
	
	private Timestamp uploadStartTime;	
	private Timestamp workbenchOpenTime;
	
	private List<DownloadData> downloadData;
	
	public SessionData() {

	}

}
