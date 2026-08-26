package com.homework.util;

import lombok.extern.slf4j.Slf4j;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.poi.hwpf.HWPFDocument;
import org.apache.poi.hwpf.extractor.WordExtractor;
import org.apache.poi.xwpf.extractor.XWPFWordExtractor;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.springframework.stereotype.Component;

import java.io.*;
import java.nio.charset.StandardCharsets;

@Slf4j
@Component
public class TextExtractorUtil {

    public String extractText(File file, String fileExt) throws IOException {
        return switch (fileExt.toLowerCase()) {
            case "pdf" -> extractTextFromPDF(file);
            case "doc" -> extractTextFromDoc(file);
            case "docx" -> extractTextFromDocx(file);
            case "txt" -> extractTextFromTxt(file);
            default -> throw new IllegalArgumentException("不支持的文件类型: " + fileExt);
        };
    }

    private String extractTextFromPDF(File file) throws IOException {
        log.info("从PDF提取文本: {}", file.getName());
        try (PDDocument document = PDDocument.load(file)) {
            PDFTextStripper stripper = new PDFTextStripper();
            String text = stripper.getText(document);
            return cleanText(text);
        }
    }

    private String extractTextFromDoc(File file) throws IOException {
        log.info("从DOC提取文本: {}", file.getName());
        try (FileInputStream fis = new FileInputStream(file);
             HWPFDocument document = new HWPFDocument(fis);
             WordExtractor extractor = new WordExtractor(document)) {
            String text = extractor.getText();
            return cleanText(text);
        }
    }

    private String extractTextFromDocx(File file) throws IOException {
        log.info("从DOCX提取文本: {}", file.getName());
        try (FileInputStream fis = new FileInputStream(file);
             XWPFDocument document = new XWPFDocument(fis);
             XWPFWordExtractor extractor = new XWPFWordExtractor(document)) {
            String text = extractor.getText();
            return cleanText(text);
        }
    }

    private String extractTextFromTxt(File file) throws IOException {
        log.info("从TXT提取文本: {}", file.getName());
        StringBuilder content = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                content.append(line).append("\n");
            }
        }
        return cleanText(content.toString());
    }

    private String cleanText(String text) {
        if (text == null) {
            return "";
        }
        text = text.replaceAll("\\s+", " ");
        text = text.replaceAll("[\\p{Cntrl}&&[^\n\t\r]]", "");
        return text.trim();
    }

    public String[] chunkText(String text, int chunkSize) {
        if (text == null || text.isEmpty()) {
            return new String[0];
        }

        int length = text.length();
        int numChunks = (length + chunkSize - 1) / chunkSize;
        String[] chunks = new String[numChunks];

        for (int i = 0; i < numChunks; i++) {
            int start = i * chunkSize;
            int end = Math.min(start + chunkSize, length);
            chunks[i] = text.substring(start, end);
        }

        return chunks;
    }
}
