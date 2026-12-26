package com.ebookmaker.service;

import java.io.IOException;
import java.sql.Timestamp;
import java.util.LinkedHashMap;
import java.util.Map;

import javax.servlet.http.HttpSession;

import org.springframework.stereotype.Service;

import com.ebookmaker.model.PdfDocument;
import com.ebookmaker.utils.SessionParams;
import com.ebookmaker.utils.Utils;

@Service
public class WorkbenchSessionService {
    private final AnalyticsService analyticsService;
    private final DocumentPreviewService previewService;
    private final Utils utils;

    public WorkbenchSessionService(final AnalyticsService analyticsService,
            final DocumentPreviewService previewService, final Utils utils) {
        this.analyticsService = analyticsService;
        this.previewService = previewService;
        this.utils = utils;
    }

    public Map<String, Object> prepareWorkbench(final PdfDocument document, final HttpSession session,
            final short previewPpi) throws IOException {
        analyticsService.logWorkbenchOpenTime((int) session.getAttribute(SessionParams.ANALYTICS_SESSION_ID),
                new Timestamp(System.currentTimeMillis()));

        final var isNewBook = utils.getBooleanSessionAttributeValue(SessionParams.IS_NEW_BOOK, session);
        final var pages = previewService.getDocumentPagesImageData(document.getBytearray(),
                previewPpi, null, null, isNewBook, true);
        final var overlaid = previewService.createOverlaidPlaceholderImage(document.getBytearray());

        if (isNewBook) {
            session.setAttribute(SessionParams.WORKBENCH_PROGRESS, null);
        }
        session.setAttribute(SessionParams.IS_NEW_BOOK, false);

        final var attributes = new LinkedHashMap<String, Object>();
        attributes.put("pages", pages);
        attributes.put("overlaid", overlaid);
        return attributes;
    }
}
