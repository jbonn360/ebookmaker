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
import com.nomadbooks.utils.SessionParams;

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

	public void addUploadSessionData(int sessionId, Timestamp uploadTime, int pages, long bookSizeBytes,
			String deviceName) {
		Session session = sessionRepo.findById(sessionId).get();

		Device device = deviceRepo.findByName(deviceName);		
		if(device == null)
			device = deviceRepo.save(new Device(deviceName));

		SessionData sessionData = new SessionData(device, pages, bookSizeBytes, uploadTime, session);
		sessionDataRepo.save(sessionData);
	}

	public int getOrCreateSessionIdIfNotExist(HttpSession session) {
		int sessionId = -1;

		if (session.getAttribute(SessionParams.ANALYTICS_SESSION_ID.value()) == null) {
			sessionId = logInitialSessionObject(new Timestamp(System.currentTimeMillis()));
			session.setAttribute(SessionParams.ANALYTICS_SESSION_ID.value(), sessionId);
		} else
			sessionId = (int) session.getAttribute(SessionParams.ANALYTICS_SESSION_ID.value());

		return sessionId;
	}
}
