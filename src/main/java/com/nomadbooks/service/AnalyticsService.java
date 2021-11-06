package com.nomadbooks.service;

import java.sql.Timestamp;

import javax.servlet.http.HttpSession;
import javax.transaction.Transactional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.nomadbooks.model.CustomDevice;
import com.nomadbooks.model.Device;
import com.nomadbooks.model.DownloadData;
import com.nomadbooks.model.Session;
import com.nomadbooks.model.SessionData;
import com.nomadbooks.repository.DownloadDataRepository;
import com.nomadbooks.repository.SessionDataRepository;
import com.nomadbooks.repository.SessionRepository;
import com.nomadbooks.repository.StandardDeviceRepository;
import com.nomadbooks.utils.SessionParams;

@Service
public class AnalyticsService {
	private final SessionRepository sessionRepo;
	private final SessionDataRepository sessionDataRepo;
	private final DeviceInfoService deviceInfoService;
	private final DownloadDataRepository downloadDataRepo;

	@Autowired
	public AnalyticsService(SessionRepository sessionRepo, SessionDataRepository sessionDataRepo,
			StandardDeviceRepository deviceRepo, DeviceInfoService deviceInfoService,
			DownloadDataRepository downloadDataRepo) {
		this.sessionRepo = sessionRepo;
		this.sessionDataRepo = sessionDataRepo;
		this.deviceInfoService = deviceInfoService;
		this.downloadDataRepo = downloadDataRepo;
	}

	public int logInitialSessionObject(Timestamp startTime) {
		Session session = new Session(startTime);

		return sessionRepo.save(session).getId();
	}

	@Transactional
	public void addUploadSessionData(int sessionId, Timestamp uploadTime, int pages, long bookSizeBytes,
			Device device) {
		final Session session = sessionRepo.findById(sessionId).get();

		if (device.isCustomDevice())
			device = deviceInfoService.persistOrLoadCustomDeviceInstance((CustomDevice) device);

		final SessionData sessionData = new SessionData(device, pages, bookSizeBytes, uploadTime, session);
		sessionDataRepo.save(sessionData);
	}

	public void addDownloadSessionData(int sessionId, int cropsTaken, int workbenchModeId, Timestamp timestamp) {
		DownloadData downloadData = new DownloadData(null, timestamp, cropsTaken);
		downloadData = downloadDataRepo.save(downloadData);
	}

	public int getOrCreateSessionIdIfNotExist(HttpSession session) {
		int sessionId = -1;

		if (session.getAttribute(SessionParams.ANALYTICS_SESSION_ID) == null) {
			sessionId = logInitialSessionObject(new Timestamp(System.currentTimeMillis()));
			session.setAttribute(SessionParams.ANALYTICS_SESSION_ID, sessionId);
		} else
			sessionId = (int) session.getAttribute(SessionParams.ANALYTICS_SESSION_ID);

		return sessionId;
	}
}
