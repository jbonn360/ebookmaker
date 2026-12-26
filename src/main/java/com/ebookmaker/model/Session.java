package com.ebookmaker.model;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.OneToMany;

@Entity
public class Session {
	@Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
	
	@OneToMany
	private List<SessionData> sessionData;
	
	private Timestamp startTime;
	
	public Session() {
		sessionData = new ArrayList<SessionData>();
	}

	public Session(final Timestamp startTime) {
		this.startTime = startTime;
	}

	public Integer getId() {
		return id;
	}

	public List<SessionData> getSessionData() {
		return sessionData;
	}

	public Timestamp getStartTime() {
		return startTime;
	}
	
	public void addSessionData(final SessionData data) {
		sessionData.add(data);
	}
}
