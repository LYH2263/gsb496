package com.homework.controller;

import com.homework.dto.*;
import com.homework.service.AdminService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.io.File;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasAuthority('ROLE_ADMIN')")
public class AdminController {

    @Autowired
    private AdminService adminService;

    @GetMapping("/class/status")
    public ApiResponse<ClassStatusResponse> getClassStatus() {
        ClassStatusResponse status = adminService.getClassStatus();
        return ApiResponse.success(status);
    }

    @GetMapping("/student/history")
    public ApiResponse<List<SubmissionInfo>> getStudentHistory(@RequestParam Long studentId) {
        List<SubmissionInfo> history = adminService.getStudentHistory(studentId);
        return ApiResponse.success(history);
    }

    @GetMapping("/student/downloadLatest")
    public ResponseEntity<Resource> downloadStudentLatest(@RequestParam Long studentId) {
        File file = adminService.getStudentLatestFile(studentId);
        String filename = adminService.getStudentLatestFileName(studentId);

        Resource resource = new FileSystemResource(file);
        String encodedFilename = URLEncoder.encode(filename, StandardCharsets.UTF_8)
                .replaceAll("\\+", "%20");

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename*=UTF-8''" + encodedFilename)
                .body(resource);
    }

    @GetMapping("/dashboard/overview")
    public ApiResponse<OverviewStatistics> getOverviewStatistics(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startTime,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endTime) {
        OverviewStatistics statistics = adminService.getOverviewStatistics(startTime, endTime);
        return ApiResponse.success(statistics);
    }

    @GetMapping("/dashboard/trend")
    public ApiResponse<List<TrendData>> getSubmissionTrend(
            @RequestParam String granularity,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startTime,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endTime) {
        List<TrendData> trendData = adminService.getSubmissionTrend(granularity, startTime, endTime);
        return ApiResponse.success(trendData);
    }

    @GetMapping("/dashboard/class-ranking")
    public ApiResponse<List<ClassRanking>> getClassRanking(
            @RequestParam(required = false, defaultValue = "submissionRate") String sortBy) {
        List<ClassRanking> rankings = adminService.getClassRanking(sortBy);
        return ApiResponse.success(rankings);
    }

    @GetMapping("/dashboard/student-profile")
    public ApiResponse<StudentProfile> getStudentProfile(@RequestParam Long studentId) {
        StudentProfile profile = adminService.getStudentProfile(studentId);
        return ApiResponse.success(profile);
    }

    @GetMapping("/dashboard/assignment-analysis")
    public ApiResponse<AssignmentAnalysis> getAssignmentAnalysis(@RequestParam Long assignmentId) {
        AssignmentAnalysis analysis = adminService.getAssignmentAnalysis(assignmentId);
        return ApiResponse.success(analysis);
    }

    @GetMapping("/dashboard/students")
    public ApiResponse<List<StudentProfile.StudentSummary>> getStudentList() {
        List<StudentProfile.StudentSummary> students = adminService.getStudentList();
        return ApiResponse.success(students);
    }
}
