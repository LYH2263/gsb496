package com.homework.controller;

import com.homework.dto.ApiResponse;
import com.homework.dto.SubmissionInfo;
import com.homework.exception.ResourceNotFoundException;
import com.homework.service.SubmissionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/submission")
public class SubmissionController {

    @Autowired
    private SubmissionService submissionService;

    @PostMapping("/upload")
    public ApiResponse<String> uploadSubmission(
            @RequestParam("file") MultipartFile file,
            Authentication authentication) {
        String username = authentication.getName();
        submissionService.uploadSubmission(username, file);
        return ApiResponse.success("作业提交成功", null);
    }

    @PostMapping("/upload/{assignmentId}")
    public ApiResponse<String> uploadSubmissionForAssignment(
            @PathVariable Long assignmentId,
            @RequestParam("file") MultipartFile file,
            Authentication authentication) {
        String username = authentication.getName();
        submissionService.uploadSubmissionForAssignment(username, assignmentId, file);
        return ApiResponse.success("作业提交成功", null);
    }

    @GetMapping("/myLatest")
    public ApiResponse<SubmissionInfo> getMyLatestSubmission(Authentication authentication) {
        String username = authentication.getName();
        SubmissionInfo submission = submissionService.getMyLatestSubmission(username);
        return ApiResponse.success(submission);
    }

    @GetMapping("/myLatest/{assignmentId}")
    public ApiResponse<SubmissionInfo> getMyLatestSubmissionForAssignment(
            @PathVariable Long assignmentId,
            Authentication authentication) {
        String username = authentication.getName();
        SubmissionInfo submission = submissionService.getMyLatestSubmissionForAssignment(username, assignmentId);
        return ApiResponse.success(submission);
    }

    @GetMapping("/myHistory")
    public ApiResponse<List<SubmissionInfo>> getMyHistory(Authentication authentication) {
        String username = authentication.getName();
        List<SubmissionInfo> history = submissionService.getMyHistory(username);
        return ApiResponse.success(history);
    }

    @GetMapping("/myHistory/{assignmentId}")
    public ApiResponse<List<SubmissionInfo>> getMyHistoryForAssignment(
            @PathVariable Long assignmentId,
            Authentication authentication) {
        String username = authentication.getName();
        List<SubmissionInfo> history = submissionService.getMyHistoryForAssignment(username, assignmentId);
        return ApiResponse.success(history);
    }

    @GetMapping("/myStatus")
    public ApiResponse<Map<String, Object>> getMyStatus(Authentication authentication) {
        String username = authentication.getName();
        Integer submitCount = submissionService.getMySubmitCount(username);
        SubmissionInfo latest = submissionService.getMyLatestSubmission(username);

        Map<String, Object> status = new HashMap<>();
        status.put("submitCount", submitCount);
        status.put("latestSubmission", latest);

        return ApiResponse.success(status);
    }

    @GetMapping("/myStatus/{assignmentId}")
    public ApiResponse<Map<String, Object>> getMyStatusForAssignment(
            @PathVariable Long assignmentId,
            Authentication authentication) {
        String username = authentication.getName();
        Integer submitCount = submissionService.getMySubmitCountForAssignment(username, assignmentId);
        SubmissionInfo latest = submissionService.getMyLatestSubmissionForAssignment(username, assignmentId);

        Map<String, Object> status = new HashMap<>();
        status.put("submitCount", submitCount);
        status.put("latestSubmission", latest);

        return ApiResponse.success(status);
    }

    @GetMapping("/downloadLatest")
    public ResponseEntity<Resource> downloadLatest(Authentication authentication) {
        String username = authentication.getName();
        File file = submissionService.getLatestSubmissionFile(username);
        SubmissionInfo info = submissionService.getMyLatestSubmission(username);
        if (info == null) {
            throw new ResourceNotFoundException("未找到提交记录");
        }

        Resource resource = new FileSystemResource(file);
        String encodedFilename = URLEncoder.encode(info.getFileOriginalName(), StandardCharsets.UTF_8)
                .replaceAll("\\+", "%20");

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename*=UTF-8''" + encodedFilename)
                .body(resource);
    }
}
