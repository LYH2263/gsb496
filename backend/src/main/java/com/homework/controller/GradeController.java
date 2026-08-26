package com.homework.controller;

import com.homework.dto.*;
import com.homework.entity.Assignment;
import com.homework.entity.Submission;
import com.homework.entity.User;
import com.homework.repository.AssignmentRepository;
import com.homework.repository.SubmissionRepository;
import com.homework.repository.UserRepository;
import com.homework.service.GradeService;
import com.homework.service.NotificationService;
import com.homework.util.JwtUtil;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

@Slf4j
@RestController
@RequestMapping("/api/grades")
@RequiredArgsConstructor
public class GradeController {

    private final GradeService gradeService;
    private final JwtUtil jwtUtil;
    private final NotificationService notificationService;
    private final SubmissionRepository submissionRepository;
    private final AssignmentRepository assignmentRepository;
    private final UserRepository userRepository;

    @PostMapping
    public ResponseEntity<ApiResponse<Void>> gradeSubmission(
            @RequestBody GradeCreateDTO gradeCreateDTO,
            HttpServletRequest request) {
        String username = getUsernameFromToken(request);
        gradeService.gradeSubmission(username, gradeCreateDTO);
        sendGradePublishNotification(gradeCreateDTO.getSubmissionId());
        return ResponseEntity.ok(ApiResponse.success(null));
    }

    private void sendGradePublishNotification(Long submissionId) {
        Optional<Submission> submissionOpt = submissionRepository.findById(submissionId);
        if (submissionOpt.isPresent()) {
            Submission submission = submissionOpt.get();
            Optional<Assignment> assignmentOpt = assignmentRepository.findById(submission.getAssignmentId());
            Optional<User> studentOpt = userRepository.findById(submission.getStudentId());

            if (assignmentOpt.isPresent() && studentOpt.isPresent()) {
                Assignment assignment = assignmentOpt.get();
                User student = studentOpt.get();

                String title = "成绩已公布：" + assignment.getTitle();
                String content = "您的作业「" + assignment.getTitle() + "」成绩已公布，请登录系统查看详情。";

                CreateNotificationRequest notificationRequest = new CreateNotificationRequest();
                notificationRequest.setUserId(student.getId());
                notificationRequest.setType("GRADE_PUBLISH");
                notificationRequest.setTitle(title);
                notificationRequest.setContent(content);
                notificationRequest.setRelatedId(assignment.getId());
                notificationRequest.setRelatedType("ASSIGNMENT");
                notificationService.createNotification(notificationRequest);
            }
        }
    }

    @GetMapping("/submission/{submissionId}")
    public ResponseEntity<ApiResponse<GradeDetailDTO>> getGradeDetail(
            @PathVariable Long submissionId) {
        GradeDetailDTO gradeDetail = gradeService.getGradeDetail(submissionId);
        return ResponseEntity.ok(ApiResponse.success(gradeDetail));
    }

    @GetMapping("/assignment/{assignmentId}/submissions")
    public ResponseEntity<ApiResponse<List<SubmissionWithGradeDTO>>> getSubmissionsWithGradeStatus(
            @PathVariable Long assignmentId) {
        List<SubmissionWithGradeDTO> submissions = gradeService.getSubmissionsWithGradeStatus(assignmentId);
        return ResponseEntity.ok(ApiResponse.success(submissions));
    }

    @GetMapping("/assignment/{assignmentId}/statistics")
    public ResponseEntity<ApiResponse<GradeStatisticsDTO>> getGradeStatistics(
            @PathVariable Long assignmentId) {
        GradeStatisticsDTO statistics = gradeService.getGradeStatistics(assignmentId);
        return ResponseEntity.ok(ApiResponse.success(statistics));
    }

    @GetMapping("/assignment/{assignmentId}/export")
    public ResponseEntity<byte[]> exportGrades(@PathVariable Long assignmentId) throws IOException {
        byte[] csvData = gradeService.exportGradesToExcel(assignmentId);
        
        String filename = "grades_" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")) + ".csv";
        
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.parseMediaType("application/csv; charset=UTF-8"));
        headers.setContentDispositionFormData(filename, filename);
        headers.setCacheControl("must-revalidate, post-check=0, pre-check=0");
        
        return ResponseEntity.ok()
                .headers(headers)
                .body(csvData);
    }

    @GetMapping("/dimensions/assignment/{assignmentId}")
    public ResponseEntity<ApiResponse<List<GradeDimensionDTO>>> getGradeDimensions(
            @PathVariable Long assignmentId) {
        List<GradeDimensionDTO> dimensions = gradeService.getGradeDimensions(assignmentId);
        return ResponseEntity.ok(ApiResponse.success(dimensions));
    }

    @PostMapping("/dimensions")
    public ResponseEntity<ApiResponse<GradeDimensionDTO>> createGradeDimension(
            @RequestBody GradeDimensionDTO dto,
            HttpServletRequest request) {
        String username = getUsernameFromToken(request);
        GradeDimensionDTO created = gradeService.createGradeDimension(username, dto);
        return ResponseEntity.ok(ApiResponse.success(created));
    }

    @DeleteMapping("/dimensions/{dimensionId}")
    public ResponseEntity<ApiResponse<Void>> deleteGradeDimension(
            @PathVariable Long dimensionId,
            HttpServletRequest request) {
        String username = getUsernameFromToken(request);
        gradeService.deleteGradeDimension(username, dimensionId);
        return ResponseEntity.ok(ApiResponse.success(null));
    }

    @GetMapping("/comment-templates")
    public ResponseEntity<ApiResponse<List<CommentTemplateDTO>>> getCommentTemplates(
            @RequestParam(required = false) Long assignmentId,
            @RequestParam(required = false) Long dimensionId) {
        List<CommentTemplateDTO> templates = gradeService.getCommentTemplates(assignmentId, dimensionId);
        return ResponseEntity.ok(ApiResponse.success(templates));
    }

    @PostMapping("/comment-templates")
    public ResponseEntity<ApiResponse<CommentTemplateDTO>> createCommentTemplate(
            @RequestBody CommentTemplateDTO dto,
            HttpServletRequest request) {
        String username = getUsernameFromToken(request);
        CommentTemplateDTO created = gradeService.createCommentTemplate(username, dto);
        return ResponseEntity.ok(ApiResponse.success(created));
    }

    @DeleteMapping("/comment-templates/{templateId}")
    public ResponseEntity<ApiResponse<Void>> deleteCommentTemplate(
            @PathVariable Long templateId,
            HttpServletRequest request) {
        String username = getUsernameFromToken(request);
        gradeService.deleteCommentTemplate(username, templateId);
        return ResponseEntity.ok(ApiResponse.success(null));
    }

    @GetMapping("/my-grades")
    public ResponseEntity<ApiResponse<List<GradeDetailDTO>>> getMyGrades(HttpServletRequest request) {
        String username = getUsernameFromToken(request);
        List<GradeDetailDTO> grades = gradeService.getStudentGrades(username);
        return ResponseEntity.ok(ApiResponse.success(grades));
    }

    private String getUsernameFromToken(HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);
            return jwtUtil.extractUsername(token);
        }
        return null;
    }
}
