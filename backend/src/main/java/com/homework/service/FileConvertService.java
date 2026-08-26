package com.homework.service;

import com.homework.exception.BusinessException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

@Slf4j
@Service
public class FileConvertService {

    private static final List<String> OFFICE_EXTENSIONS = Arrays.asList(
            "doc", "docx", "xls", "xlsx", "ppt", "pptx", "odt", "ods", "odp"
    );

    @Value("${file.upload.path}")
    private String uploadPath;

    @Value("${file.convert.path}")
    private String convertPath;

    @Value("${libreoffice.path:libreoffice}")
    private String libreOfficePath;

    private final Map<Long, String> conversionStatus = new ConcurrentHashMap<>();
    private final ExecutorService conversionExecutor = Executors.newFixedThreadPool(3);

    public boolean needConvert(String fileExt) {
        return OFFICE_EXTENSIONS.contains(fileExt.toLowerCase());
    }

    public String getConversionStatus(Long submissionId) {
        return conversionStatus.getOrDefault(submissionId, "NOT_STARTED");
    }

    public Future<String> convertToPdfAsync(Long submissionId, String sourceFileName, String originalFileName) {
        conversionStatus.put(submissionId, "PROCESSING");
        return conversionExecutor.submit(() -> {
            try {
                String resultPath = convertToPdf(sourceFileName, originalFileName);
                conversionStatus.put(submissionId, "COMPLETED");
                return resultPath;
            } catch (Exception e) {
                log.error("File conversion failed for submission {}: {}", submissionId, e.getMessage(), e);
                conversionStatus.put(submissionId, "FAILED");
                throw new BusinessException("文件转换失败: " + e.getMessage());
            }
        });
    }

    public String convertToPdf(String sourceFileName, String originalFileName) throws IOException, InterruptedException {
        log.info("Starting PDF conversion for file: {}", sourceFileName);

        Path sourcePath = Paths.get(uploadPath, sourceFileName);
        if (!Files.exists(sourcePath)) {
            throw new BusinessException("源文件不存在");
        }

        Path convertDir = Paths.get(convertPath);
        if (!Files.exists(convertDir)) {
            Files.createDirectories(convertDir);
        }

        String outputFileName = UUID.randomUUID().toString() + ".pdf";
        Path outputPath = convertDir.resolve(outputFileName);

        ProcessBuilder processBuilder = new ProcessBuilder(
                libreOfficePath,
                "--headless",
                "--nologo",
                "--nodefault",
                "--norestore",
                "--nolockcheck",
                "--convert-to", "pdf",
                "--outdir", convertDir.toString(),
                sourcePath.toString()
        );

        processBuilder.redirectErrorStream(true);
        Process process = processBuilder.start();

        int exitCode = process.waitFor();
        if (exitCode != 0) {
            log.error("LibreOffice conversion failed with exit code: {}", exitCode);
            throw new BusinessException("文件转换失败，请检查LibreOffice配置");
        }

        Path convertedFile = convertDir.resolve(
                sourceFileName.substring(0, sourceFileName.lastIndexOf('.')) + ".pdf"
        );

        if (Files.exists(convertedFile)) {
            Files.move(convertedFile, outputPath);
            log.info("File converted successfully: {}", outputFileName);
            return outputFileName;
        } else {
            throw new BusinessException("转换后的PDF文件未生成");
        }
    }

    public File getConvertedFile(String convertedFileName) {
        Path filePath = Paths.get(convertPath, convertedFileName);
        File file = filePath.toFile();
        if (!file.exists()) {
            throw new BusinessException("转换后的文件不存在");
        }
        return file;
    }

    public boolean checkConvertedFileExists(String convertedFileName) {
        if (convertedFileName == null) {
            return false;
        }
        Path filePath = Paths.get(convertPath, convertedFileName);
        return Files.exists(filePath);
    }

    public void cleanupConvertedFile(String convertedFileName) {
        try {
            Path filePath = Paths.get(convertPath, convertedFileName);
            Files.deleteIfExists(filePath);
        } catch (IOException e) {
            log.warn("Failed to cleanup converted file: {}", convertedFileName, e);
        }
    }
}
