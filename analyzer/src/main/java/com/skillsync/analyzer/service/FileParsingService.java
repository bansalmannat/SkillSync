package com.skillsync.analyzer.service;

import com.skillsync.analyzer.exception.InvalidFileTypeException;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.poi.xwpf.extractor.XWPFWordExtractor;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;

@Service
public class FileParsingService {

    public String extractText(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new InvalidFileTypeException("Invalid file type. Please upload a PDF or Docx.");
        }

        String fileName = file.getOriginalFilename();
        if (fileName == null) {
            throw new InvalidFileTypeException("Invalid file type. Please upload a PDF or Docx.");
        }

        String lowerCaseFileName = fileName.toLowerCase();

        try {
            if (lowerCaseFileName.endsWith(".pdf")) {
                try (PDDocument document = Loader.loadPDF(file.getBytes())) {
                    PDFTextStripper stripper = new PDFTextStripper();
                    return stripper.getText(document);
                }
            } else if (lowerCaseFileName.endsWith(".docx")) {
                try (InputStream is = file.getInputStream();
                     XWPFDocument document = new XWPFDocument(is);
                     XWPFWordExtractor extractor = new XWPFWordExtractor(document)) {
                    return extractor.getText();
                }
            } else {
                throw new InvalidFileTypeException("Invalid file type. Please upload a PDF or Docx.");
            }
        } catch (Exception e) {
            System.err.println("Error during file extraction: " + e.getMessage());
            e.printStackTrace();
            return "Error parsing file: " + e.getMessage();
        }
    }
}
