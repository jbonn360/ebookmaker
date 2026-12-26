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
	public AnalyticsService(final SessionRepository sessionRepo, final SessionDataRepository sessionDataRepo,
			final StandardDeviceRepository deviceRepo, final DeviceInfoService deviceInfoService,
			final DownloadDataRepository downloadDataRepo, final WorkbenchModeRepository workbenchModeRepo) {
		this.sessionRepo = sessionRepo;
		this.sessionDataRepo = sessionDataRepo;
		this.deviceInfoService = deviceInfoService;
		this.downloadDataRepo = downloadDataRepo;
		this.workbenchModeRepo = workbenchModeRepo;
	}

	public int logInitialSessionObject(final Timestamp startTime) {
		final var session = new Session(startTime);

		return sessionRepo.save(session).getId();
	}

	@Transactional
	public void logUploadSessionData(final int containerSessionId, final Timestamp uploadTime, final int pages, final long bookSizeBytes,
			final Device device, final HttpSession httpSession) {
		final var session = sessionRepo.findById(containerSessionId).get();

		final var resolvedDevice = device.isCustomDevice()
				? deviceInfoService.persistOrLoadCustomDeviceInstance((CustomDevice) device) : device;
		final var sessionData = sessionDataRepo.save(new SessionData(resolvedDevice, pages, bookSizeBytes, uploadTime, session));

		httpSession.setAttribute(SessionParams.ANALYTICS_SESSION_ID, sessionData.getId());
	}
	
	public void logWorkbenchOpenTime(final int sessionDataId, final Timestamp openTime) {
		final var sessionData = sessionDataRepo.findById(sessionDataId).get();
		
		sessionData.setWorkbenchOpenTime(openTime);
		sessionDataRepo.save(sessionData);
	}

	@Transactional
	public void logDownloadSessionData(final WorkbenchData workbenchData, final Timestamp timestamp, final HttpSession httpsSession) {
		final var sessionId = (int) httpsSession.getAttribute(SessionParams.ANALYTICS_SESSION_ID);
		
		final var session = sessionDataRepo.findById(sessionId).get();
		final var workbenchMode = workbenchModeRepo.findByNameIgnoreCase(workbenchData.getWorkbenchMode());

		DownloadData downloadData = new DownloadData(workbenchMode, session, timestamp, workbenchData.getNumberOfCropsTaken());
		downloadData = downloadDataRepo.save(downloadData);
	}

	public int getOrCreateSessionIdIfNotExist(final HttpSession session) {
		int sessionId = -1;

		if (session.getAttribute(SessionParams.ANALYTICS_CONTAINER_SESSION_ID) == null) {
			sessionId = logInitialSessionObject(new Timestamp(System.currentTimeMillis()));
			session.setAttribute(SessionParams.ANALYTICS_CONTAINER_SESSION_ID, sessionId);
		} else
			sessionId = (int) session.getAttribute(SessionParams.ANALYTICS_CONTAINER_SESSION_ID);

		return sessionId;
	}
}
