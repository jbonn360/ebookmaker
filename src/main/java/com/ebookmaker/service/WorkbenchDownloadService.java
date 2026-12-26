package com.ebookmaker.service;

import java.io.IOException;
import java.sql.Timestamp;

import javax.servlet.http.HttpSession;

import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ebookmaker.model.Device;
import com.ebookmaker.model.PdfDocument;
import com.ebookmaker.model.WorkbenchData;

@Service
public class WorkbenchDownloadService {
    private final DocumentProcessingService documentService;
    private final AnalyticsService analyticsService;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public WorkbenchDownloadService(final DocumentProcessingService documentService,
            final AnalyticsService analyticsService) {
        this.documentService = documentService;
        this.analyticsService = analyticsService;
    }

    public Download prepareDownload(final String data, final Device device,
            final PdfDocument document, final HttpSession session) throws IOException {
        final var workbenchData = objectMapper.readValue(data, WorkbenchData.class);
        final var bytes = documentService.processDocument(document.getBytearray(), workbenchData);
        final var name = documentService.getDocumentNameForDownload(device.getName(), document.getFileName());
        analyticsService.logDownloadSessionData(workbenchData, new Timestamp(System.currentTimeMillis()), session);
        return new Download(name, bytes);
    }

    public static final class Download {
        private final String name;
        private final byte[] bytes;

        private Download(final String name, final byte[] bytes) {
            this.name = name;
            this.bytes = bytes;
        }

        public String getName() {
            return name;
        }

        public byte[] getBytes() {
            return bytes;
        }
    }
}
