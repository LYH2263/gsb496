package com.homework.controller;

import com.homework.dto.ApiResponse;
import com.homework.dto.AnnotationDTO;
import com.homework.dto.PreviewHistoryDTO;
import com.homework.dto.PreviewResponse;
import com.homework.dto.SubmissionInfo;
import com.homework.entity.Submission;
import com.homework.service.FileConvertService;
import com.homework.service.PreviewService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.io.File;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/preview")
public class PreviewController {

    @Autowired
    private PreviewService previewService;

    @Autowired
    private FileConvertService fileConvertService;

    @GetMapping("/info/{submissionId}")
    public ApiResponse<PreviewResponse> getPreviewInfo(
            @PathVariable Long submissionId,
            Authentication authentication) {
        String username = authentication.getName();
        PreviewResponse response = previewService.getPreviewInfo(submissionId, username);
        return ApiResponse.success(response);
    }

    @PostMapping("/convert/{submissionId}")
    public ApiResponse<PreviewResponse> startConversion(
            @PathVariable Long submissionId,
            Authentication authentication) throws Exception {
        String username = authentication.getName();
        PreviewResponse response = previewService.startConversion(submissionId, username);
        return ApiResponse.success(response);
    }

    @GetMapping("/download/{submissionId}")
    public ResponseEntity<Resource> downloadFile(
            @PathVariable Long submissionId,
            Authentication authentication) {
        log.info("Downloading file for submission: {}", submissionId);

        Submission submission = previewService.getSubmissionById(submissionId);
        File file = new File("uploads/" + submission.getFileStorageName());

        if (!file.exists()) {
            return ResponseEntity.notFound().build();
        }

        Resource resource = new FileSystemResource(file);
        String encodedFilename = URLEncoder.encode(submission.getFileOriginalName(), StandardCharsets.UTF_8)
                .replaceAll("\\+", "%20");

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "inline; filename*=UTF-8''" + encodedFilename)
                .body(resource);
    }

    @GetMapping("/downloadConverted/{fileName}")
    public ResponseEntity<Resource> downloadConvertedFile(
            @PathVariable String fileName,
            Authentication authentication) {
        log.info("Downloading converted file: {}", fileName);

        File file = fileConvertService.getConvertedFile(fileName);

        if (!file.exists()) {
            return ResponseEntity.notFound().build();
        }

        Resource resource = new FileSystemResource(file);

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "inline; filename*=UTF-8''" + fileName)
                .body(resource);
    }

    @PostMapping("/start/{submissionId}")
    public ApiResponse<Void> recordPreviewStart(
            @PathVariable Long submissionId,
            Authentication authentication) {
        String username = authentication.getName();
        previewService.recordPreviewStart(submissionId, username);
        return ApiResponse.success(null);
    }

    @PostMapping("/end/{submissionId}")
    public ApiResponse<Void> recordPreviewEnd(
            @PathVariable Long submissionId,
            @RequestBody Map<String, Integer> params,
            Authentication authentication) {
        String username = authentication.getName();
        Integer durationSeconds = params.get("durationSeconds");
        Integer pageCount = params.get("pageCount");
        Integer lastPage = params.get("lastPage");
        previewService.updatePreviewEnd(submissionId, username, durationSeconds, pageCount, lastPage);
        return ApiResponse.success(null);
    }

    @GetMapping("/history")
    public ApiResponse<List<PreviewHistoryDTO>> getPreviewHistory(Authentication authentication) {
        String username = authentication.getName();
        List<PreviewHistoryDTO> history = previewService.getPreviewHistory(username);
        return ApiResponse.success(history);
    }

    @GetMapping("/history/recent")
    public ApiResponse<List<PreviewHistoryDTO>> getRecentPreviewHistory(
            @RequestParam(defaultValue = "10") int limit,
            Authentication authentication) {
        String username = authentication.getName();
        List<PreviewHistoryDTO> history = previewService.getRecentPreviewHistory(username, limit);
        return ApiResponse.success(history);
    }

    @GetMapping("/recent")
    public ApiResponse<List<SubmissionInfo>> getRecentlyViewedSubmissions(
            @RequestParam(defaultValue = "10") int limit,
            Authentication authentication) {
        String username = authentication.getName();
        List<SubmissionInfo> submissions = previewService.getRecentlyViewedSubmissions(username, limit);
        return ApiResponse.success(submissions);
    }

    @PostMapping("/annotation")
    public ApiResponse<AnnotationDTO> saveAnnotation(
            @RequestBody AnnotationDTO annotationDTO,
            Authentication authentication) {
        String username = authentication.getName();
        AnnotationDTO saved = previewService.saveAnnotation(annotationDTO, username);
        return ApiResponse.success(saved);
    }

    @PutMapping("/annotation/{annotationId}")
    public ApiResponse<AnnotationDTO> updateAnnotation(
            @PathVariable Long annotationId,
            @RequestBody AnnotationDTO annotationDTO,
            Authentication authentication) {
        String username = authentication.getName();
        AnnotationDTO updated = previewService.updateAnnotation(annotationId, annotationDTO, username);
        return ApiResponse.success(updated);
    }

    @DeleteMapping("/annotation/{annotationId}")
    public ApiResponse<Void> deleteAnnotation(
            @PathVariable Long annotationId,
            Authentication authentication) {
        String username = authentication.getName();
        previewService.deleteAnnotation(annotationId, username);
        return ApiResponse.success(null);
    }

    @GetMapping("/annotation/submission/{submissionId}")
    public ApiResponse<List<AnnotationDTO>> getAnnotationsBySubmission(
            @PathVariable Long submissionId) {
        List<AnnotationDTO> annotations = previewService.getAnnotationsBySubmission(submissionId);
        return ApiResponse.success(annotations);
    }

    @GetMapping("/annotation/submission/{submissionId}/page/{pageNumber}")
    public ApiResponse<List<AnnotationDTO>> getAnnotationsBySubmissionAndPage(
            @PathVariable Long submissionId,
            @PathVariable Integer pageNumber) {
        List<AnnotationDTO> annotations = previewService.getAnnotationsBySubmissionAndPage(submissionId, pageNumber);
        return ApiResponse.success(annotations);
    }
}
