package com.ebookmaker.service;

import java.sql.Timestamp;

import javax.servlet.http.HttpSession;
import javax.transaction.Transactional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ebookmaker.model.CustomDevice;
import com.ebookmaker.model.Device;
import com.ebookmaker.model.DownloadData;
import com.ebookmaker.model.Session;
import com.ebookmaker.model.SessionData;
import com.ebookmaker.model.WorkbenchData;
import com.ebookmaker.model.WorkbenchMode;
import com.ebookmaker.repository.DownloadDataRepository;
import com.ebookmaker.repository.SessionDataRepository;
import com.ebookmaker.repository.SessionRepository;
import com.ebookmaker.repository.StandardDeviceRepository;
import com.ebookmaker.repository.WorkbenchModeRepository;
import com.ebookmaker.utils.SessionParams;

@Service
public class AnalyticsService {
	private final SessionRepository sessionRepo;
	private final SessionDataRepository sessionDataRepo;
	private final DeviceInfoService deviceInfoService;
	private final DownloadDataRepository downloadDataRepo;
	private final WorkbenchModeRepository workbenchModeRepo;

	@Autowired
	public AnalyticsService(SessionRepository sessionRepo, SessionDataRepository sessionDataRepo,
			StandardDeviceRepository deviceRepo, DeviceInfoService deviceInfoService,
			DownloadDataRepository downloadDataRepo, WorkbenchModeRepository workbenchModeRepo) {
		this.sessionRepo = sessionRepo;
		this.sessionDataRepo = sessionDataRepo;
		this.deviceInfoService = deviceInfoService;
		this.downloadDataRepo = downloadDataRepo;
		this.workbenchModeRepo = workbenchModeRepo;
	}

	public int logInitialSessionObject(Timestamp startTime) {
		Session session = new Session(startTime);

		return sessionRepo.save(session).getId();
	}

	@Transactional
	public void logUploadSessionData(int containerSessionId, Timestamp uploadTime, int pages, long bookSizeBytes,
			Device device, final HttpSession httpSession) {
		final Session session = sessionRepo.findById(containerSessionId).get();

		if (device.isCustomDevice())
			device = deviceInfoService.persistOrLoadCustomDeviceInstance((CustomDevice) device);

		SessionData sessionData = new SessionData(device, pages, bookSizeBytes, uploadTime, session);
		sessionData = sessionDataRepo.save(sessionData);

		httpSession.setAttribute(SessionParams.ANALYTICS_SESSION_ID, sessionData.getId());
	}
	
	public void logWorkbenchOpenTime(int sessionDataId, final Timestamp openTime) {
		final SessionData sessionData = sessionDataRepo.findById(sessionDataId).get();
		
		sessionData.setWorkbenchOpenTime(openTime);
		sessionDataRepo.save(sessionData);
	}

	@Transactional
	public void logDownloadSessionData(WorkbenchData workbenchData, Timestamp timestamp, HttpSession httpsSession) {
		int sessionId = (int) httpsSession.getAttribute(SessionParams.ANALYTICS_SESSION_ID);
		
		final SessionData session = sessionDataRepo.findById(sessionId).get();
		final WorkbenchMode workbenchMode = workbenchModeRepo.findByNameIgnoreCase(workbenchData.getWorkbenchMode());

		DownloadData downloadData = new DownloadData(workbenchMode, session, timestamp, workbenchData.getNumberOfCropsTaken());
		downloadData = downloadDataRepo.save(downloadData);
	}

	public int getOrCreateSessionIdIfNotExist(HttpSession session) {
		int sessionId = -1;

		if (session.getAttribute(SessionParams.ANALYTICS_CONTAINER_SESSION_ID) == null) {
			sessionId = logInitialSessionObject(new Timestamp(System.currentTimeMillis()));
			session.setAttribute(SessionParams.ANALYTICS_CONTAINER_SESSION_ID, sessionId);
		} else
			sessionId = (int) session.getAttribute(SessionParams.ANALYTICS_CONTAINER_SESSION_ID);

		return sessionId;
	}
}
