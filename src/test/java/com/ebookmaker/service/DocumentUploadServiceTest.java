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

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.sql.Timestamp;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.web.multipart.MultipartFile;

import com.ebookmaker.model.Device;
import com.ebookmaker.model.PdfDocument;
import com.ebookmaker.utils.SessionParams;

class DocumentUploadServiceTest {
    @Test
    void storesDocumentAndLogsUpload() throws Exception {
        final var bytes = new ByteArrayOutputStream();
        
        try (final var pdf = new PDDocument()) {
            pdf.addPage(new PDPage());
            pdf.addPage(new PDPage());
            pdf.save(bytes);
        }
        
        final var content = bytes.toByteArray();
        final var file = mock(MultipartFile.class);
        final var device = mock(Device.class);
        final var request = mock(HttpServletRequest.class);
        final var session = mock(HttpSession.class);
        final var analytics = mock(AnalyticsService.class);
        
        when(file.getBytes()).thenReturn(content);
        when(file.getOriginalFilename()).thenReturn("book.pdf");
        when(file.getSize()).thenReturn((long) content.length);
        when(request.getSession()).thenReturn(session);
        when(analytics.getOrCreateSessionIdIfNotExist(session)).thenReturn(42);

        new DocumentUploadService(analytics).prepareUpload(file, device, request);

        final var document = ArgumentCaptor.forClass(PdfDocument.class);
        
        verify(session).setAttribute(eq(SessionParams.PDF_DOCUMENT), document.capture());
        assertArrayEquals(content, document.getValue().getBytearray());
        assertEquals("book.pdf", document.getValue().getFileName());
        assertEquals(content.length, document.getValue().getFileSize());
        assertEquals(2, document.getValue().getPages());
        verify(session).setAttribute(SessionParams.DEVICE, device);
        verify(session).setAttribute(SessionParams.IS_NEW_BOOK, true);
        verify(analytics).logUploadSessionData(eq(42), any(Timestamp.class), eq(2),
                eq((long) content.length), eq(device), eq(session));
    }

    @Test
    void rejectsInvalidPdfBeforeCreatingSessionOrLogging() throws Exception {
        final var file = mock(MultipartFile.class);
        final var request = mock(HttpServletRequest.class);
        final var analytics = mock(AnalyticsService.class);
        
        when(file.getBytes()).thenReturn(new byte[] { 1, 2, 3 });

        assertThrows(IOException.class, () -> new DocumentUploadService(analytics)
                .prepareUpload(file, null, request));
        verifyNoInteractions(request, analytics);
    }
}
