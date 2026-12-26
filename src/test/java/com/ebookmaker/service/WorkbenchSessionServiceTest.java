package com.ebookmaker.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.io.IOException;
import java.sql.Timestamp;
import java.util.List;

import javax.servlet.http.HttpSession;

import org.junit.jupiter.api.Test;

import com.ebookmaker.model.PdfDocument;
import com.ebookmaker.utils.SessionParams;
import com.ebookmaker.utils.Utils;

class WorkbenchSessionServiceTest {
    
    private final AnalyticsService analytics = mock(AnalyticsService.class);
    private final DocumentPreviewService previews = mock(DocumentPreviewService.class);
    private final HttpSession session = mock(HttpSession.class);
    private final byte[] bytes = { 1, 2 };
    private final PdfDocument document = new PdfDocument(bytes, "book.pdf", bytes.length, 1);
    private final WorkbenchSessionService service = new WorkbenchSessionService(analytics, previews, new Utils());

    @Test
    void resetsProgressForNewBookAndReturnsPreviews() throws Exception {
        when(session.getAttribute(SessionParams.ANALYTICS_SESSION_ID)).thenReturn(17);
        when(session.getAttribute(SessionParams.IS_NEW_BOOK)).thenReturn(true);
        when(previews.getDocumentPagesImageData(bytes, (short) 16, null, null, true, true))
                .thenReturn(List.of("page"));
        when(previews.createOverlaidPlaceholderImage(bytes)).thenReturn("overlay");

        final var attributes = service.prepareWorkbench(document, session, (short) 16);

        assertEquals(List.of("page"), attributes.get("pages"));
        assertEquals("overlay", attributes.get("overlaid"));
        
        verify(session).setAttribute(SessionParams.WORKBENCH_PROGRESS, null);
        verify(session).setAttribute(SessionParams.IS_NEW_BOOK, false);
        verify(analytics).logWorkbenchOpenTime(eq(17), any(Timestamp.class));
    }

    @Test
    void preservesProgressForExistingBook() throws Exception {
        when(session.getAttribute(SessionParams.ANALYTICS_SESSION_ID)).thenReturn(17);
        when(session.getAttribute(SessionParams.IS_NEW_BOOK)).thenReturn(false);
        when(previews.getDocumentPagesImageData(bytes, (short) 16, null, null, false, true))
                .thenReturn(List.of("page"));

        service.prepareWorkbench(document, session, (short) 16);

        verify(session, never()).setAttribute(eq(SessionParams.WORKBENCH_PROGRESS), any());
        verify(session).setAttribute(SessionParams.IS_NEW_BOOK, false);
    }

    @Test
    void keepsNewBookStateWhenPreviewFails() throws Exception {
        when(session.getAttribute(SessionParams.ANALYTICS_SESSION_ID)).thenReturn(17);
        when(session.getAttribute(SessionParams.IS_NEW_BOOK)).thenReturn(true);
        when(previews.getDocumentPagesImageData(bytes, (short) 16, null, null, true, true))
                .thenThrow(new IOException("Preview failed"));

        assertThrows(IOException.class, () -> service.prepareWorkbench(document, session, (short) 16));

        verify(session, never()).setAttribute(eq(SessionParams.WORKBENCH_PROGRESS), any());
        verify(session, never()).setAttribute(eq(SessionParams.IS_NEW_BOOK), any());
        verify(previews, never()).createOverlaidPlaceholderImage(bytes);
    }
}
