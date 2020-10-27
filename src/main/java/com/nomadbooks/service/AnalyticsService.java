package com.nomadbooks.service;

import java.sql.Timestamp;

import javax.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.nomadbooks.model.Device;
import com.nomadbooks.model.Session;
import com.nomadbooks.model.SessionData;
import com.nomadbooks.repository.DeviceRepository;
import com.nomadbooks.repository.SessionDataRepository;
import com.nomadbooks.repository.SessionRepository;

@Service
public class AnalyticsService {
	private final SessionRepository sessionRepo;
	private final SessionDataRepository sessionDataRepo;
	private final DeviceRepository deviceRepo;

	@Autowired
	public AnalyticsService(SessionRepository sessionRepo, SessionDataRepository sessionDataRepo,
			DeviceRepository deviceRepo) {
		this.sessionRepo = sessionRepo;
		this.sessionDataRepo = sessionDataRepo;
		this.deviceRepo = deviceRepo;
	}

	public int logInitialSessionObject(Timestamp startTime) {
		Session session = new Session(startTime);

		return sessionRepo.save(session).getId();
	}

	public void addUploadSessionData(int sessionId, Timestamp uploadTime, int pages, long bookSizeKb,
			String deviceName) {
		Session session = sessionRepo.findById(sessionId).get();

		Device device = deviceRepo.findByName(deviceName);		
		if(device == null)
			device = deviceRepo.save(new Device(deviceName));

		SessionData sessionData = new SessionData(device, pages, bookSizeKb, uploadTime, session);
		sessionDataRepo.save(sessionData);

		//session.addSessionData(sessionData);
		//sessionRepo.save(session);
	}

	public int getOrCreateSessionIdIfNotExist(HttpSession session) {
		int sessionId = -1;

		if (session.getAttribute("sessionId") == null) {
			sessionId = logInitialSessionObject(new Timestamp(System.currentTimeMillis()));
			session.setAttribute("sessionId", sessionId);
		} else
			sessionId = (int) session.getAttribute("sessionId");

		return sessionId;
	}
}
