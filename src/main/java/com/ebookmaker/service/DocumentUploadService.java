package com.ebookmaker.service;

import java.io.IOException;
import java.sql.Timestamp;

import javax.servlet.http.HttpServletRequest;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.ebookmaker.model.Device;
import com.ebookmaker.model.PdfDocument;
import com.ebookmaker.utils.SessionParams;

@Service
public class DocumentUploadService {
    private final AnalyticsService analyticsService;

    public DocumentUploadService(final AnalyticsService analyticsService) {
        this.analyticsService = analyticsService;
    }

    public void prepareUpload(final MultipartFile file, final Device device,
            final HttpServletRequest request) throws IOException {
        final var documentBytes = file.getBytes();
        final int pageCount;
        try (final var document = PDDocument.load(documentBytes)) {
            pageCount = document.getNumberOfPages();
        }
        final var pdfDocument = new PdfDocument(documentBytes, file.getOriginalFilename(), file.getSize(), pageCount);
        final var session = request.getSession();
        session.setAttribute(SessionParams.PDF_DOCUMENT, pdfDocument);
        session.setAttribute(SessionParams.DEVICE, device);
        session.setAttribute(SessionParams.IS_NEW_BOOK, true);

        final var sessionId = analyticsService.getOrCreateSessionIdIfNotExist(session);
        analyticsService.logUploadSessionData(sessionId, new Timestamp(System.currentTimeMillis()),
                pageCount, file.getSize(), device, session);
    }
}
