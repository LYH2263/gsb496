package com.homework.controller;

import com.homework.dto.ApiResponse;
import com.homework.dto.PlagiarismCheckRequest;
import com.homework.dto.PlagiarismCheckResultDTO;
import com.homework.dto.PlagiarismResultDTO;
import com.homework.service.PlagiarismCheckService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/plagiarism")
public class PlagiarismCheckController {

    @Autowired
    private PlagiarismCheckService plagiarismCheckService;

    @PostMapping("/check")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<PlagiarismCheckResultDTO> startPlagiarismCheck(
            @RequestBody PlagiarismCheckRequest request) {
        log.info("Starting plagiarism check for assignment: {}", request.getAssignmentId());
        PlagiarismCheckResultDTO result = plagiarismCheckService.startPlagiarismCheck(request);
        return ApiResponse.success(result);
    }

    @GetMapping("/check/{checkId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<PlagiarismCheckResultDTO> getCheckResult(@PathVariable Long checkId) {
        log.info("Getting plagiarism check result for checkId: {}", checkId);
        PlagiarismCheckResultDTO result = plagiarismCheckService.getCheckResult(checkId);
        return ApiResponse.success(result);
    }

    @GetMapping("/history/{assignmentId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<List<PlagiarismCheckResultDTO>> getCheckHistory(@PathVariable Long assignmentId) {
        log.info("Getting plagiarism check history for assignment: {}", assignmentId);
        List<PlagiarismCheckResultDTO> history = plagiarismCheckService.getCheckHistory(assignmentId);
        return ApiResponse.success(history);
    }

    @GetMapping("/result/{resultId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<PlagiarismResultDTO> getResultDetail(@PathVariable Long resultId) {
        log.info("Getting plagiarism result detail for resultId: {}", resultId);
        PlagiarismResultDTO result = plagiarismCheckService.getResultDetail(resultId);
        return ApiResponse.success(result);
    }

    @DeleteMapping("/check/{checkId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Void> deleteCheck(@PathVariable Long checkId) {
        log.info("Deleting plagiarism check: {}", checkId);
        plagiarismCheckService.deleteCheck(checkId);
        return ApiResponse.success(null);
    }

    @GetMapping("/statistics/{assignmentId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Map<String, Object>> getStatistics(@PathVariable Long assignmentId) {
        log.info("Getting plagiarism statistics for assignment: {}", assignmentId);
        Map<String, Object> statistics = plagiarismCheckService.getStatistics(assignmentId);
        return ApiResponse.success(statistics);
    }
}
