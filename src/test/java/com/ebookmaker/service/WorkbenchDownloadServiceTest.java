package com.ebookmaker.service;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.io.IOException;
import java.sql.Timestamp;

import javax.servlet.http.HttpSession;

import org.junit.jupiter.api.Test;

import com.ebookmaker.model.Device;
import com.ebookmaker.model.PdfDocument;
import com.ebookmaker.model.WorkbenchData;

class WorkbenchDownloadServiceTest {
    @Test
    void preparesDownloadAndLogsTheExport() throws Exception {
        final var documents = mock(DocumentProcessingService.class);
        final var analytics = mock(AnalyticsService.class);
        final var device = mock(Device.class);
        final var session = mock(HttpSession.class);
        final var input = new byte[] { 1, 2 };
        final var output = new byte[] { 3, 4 };
        final var document = new PdfDocument(input, "book.pdf", input.length, 1);
        
        when(device.getName()).thenReturn("Reader");
        when(documents.processDocument(eq(input), any(WorkbenchData.class))).thenReturn(output);
        when(documents.getDocumentNameForDownload("Reader", "book.pdf")).thenReturn("reader-book.pdf");

        final var download = new WorkbenchDownloadService(documents, analytics)
                .prepareDownload("{\"workbenchMode\":\"Page-by-page\"}", device, document, session);

        assertEquals("reader-book.pdf", download.getName());
        assertArrayEquals(output, download.getBytes());
        verify(analytics).logDownloadSessionData(any(WorkbenchData.class), any(Timestamp.class), eq(session));
    }

    @Test
    void rejectsInvalidJsonBeforeProcessingOrLogging() throws Exception {
        final var documents = mock(DocumentProcessingService.class);
        final var analytics = mock(AnalyticsService.class);
        final var service = new WorkbenchDownloadService(documents, analytics);

        assertThrows(IOException.class, () -> service.prepareDownload("{", null, null, null));
        verifyNoInteractions(documents, analytics);
    }
}
