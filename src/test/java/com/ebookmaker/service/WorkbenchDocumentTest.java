package com.ebookmaker.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.PDResources;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.junit.jupiter.api.Test;

import com.ebookmaker.model.BookPage;
import com.ebookmaker.model.CroppedPage;
import com.ebookmaker.model.ScreenSize;
import com.ebookmaker.model.ViewPort;
import com.ebookmaker.model.WorkbenchData;
import com.ebookmaker.utils.Utils;

class WorkbenchDocumentTest {
    @Test
    void switchingDocumentsInvalidatesPreviewCache() throws Exception {
        byte[] first = pdf(1);
        byte[] second = pdf(2);
        DocumentPreviewService previews = new DocumentPreviewService(new Utils());
        try {
            assertEquals(1, previews.getDocumentPagesImageData(first, (short) 16, null, null, false, false).size());
            assertEquals(2, previews.getDocumentPagesImageData(second, (short) 16, null, null, false, false).size());
            assertNull(previews.overlayPageImages(first));
            assertNotNull(previews.overlayPageImages(second));
            previews.clearCache();
            assertNull(previews.overlayPageImages(second));
            assertEquals(1, previews.getDocumentPagesImageData(first, (short) 16, null, null, false, false).size());
        } finally {
            previews.destroySessionObjects();
        }
    }

    @Test
    void concurrentExportsCanUseTheSameUploadedBytes() throws Exception {
        byte[] input = pdf(1);
        BookPage page = new com.fasterxml.jackson.databind.ObjectMapper().readValue(
                "{\"width\":100,\"height\":100,\"crops\":[{\"x\":0,\"y\":0,\"rotation\":0,\"scaleX\":1,\"scaleY\":1}]}",
                BookPage.class);
        WorkbenchData data = new WorkbenchData(new ViewPort(0, 0, 100, 100), "Page-by-page",
                List.of(page), 0, List.of(), new ScreenSize((short) 100, (short) 100));
        DocumentProcessingService service = new DocumentProcessingService(new Utils());
        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            List<Callable<byte[]>> jobs = new ArrayList<>();
            for (int i = 0; i < 4; i++) jobs.add(() -> service.processDocument(input, data));
            for (Future<byte[]> result : executor.invokeAll(jobs)) {
                try (PDDocument output = PDDocument.load(result.get())) {
                    assertEquals(1, output.getNumberOfPages());
                }
            }
        } finally {
            executor.shutdownNow();
        }
    }

    private byte[] pdf(int pages) throws IOException {
        try (PDDocument document = new PDDocument(); ByteArrayOutputStream bytes = new ByteArrayOutputStream()) {
            for (int i = 0; i < pages; i++) {
                PDPage page = new PDPage(new PDRectangle(100, 100));
                page.setResources(new PDResources());
                document.addPage(page);
                try (PDPageContentStream content = new PDPageContentStream(document, page)) {
                    content.addRect(10, 10, 50, 50);
                    content.fill();
                }
            }
            document.save(bytes);
            return bytes.toByteArray();
        }
    }
}
