package com.homework.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.homework.dto.*;
import com.homework.entity.*;
import com.homework.exception.BusinessException;
import com.homework.exception.ResourceNotFoundException;
import com.homework.repository.*;
import com.homework.util.SimilarityCalculator;
import com.homework.util.TextExtractorUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.File;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Collectors;

@Slf4j
@Service
public class PlagiarismCheckService {

    @Autowired
    private PlagiarismCheckRepository plagiarismCheckRepository;

    @Autowired
    private PlagiarismResultRepository plagiarismResultRepository;

    @Autowired
    private SubmissionRepository submissionRepository;

    @Autowired
    private AssignmentRepository assignmentRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TextExtractorUtil textExtractorUtil;

    @Autowired
    private SimilarityCalculator similarityCalculator;

    @Autowired
    private ObjectMapper objectMapper;

    @Value("${file.upload.path}")
    private String uploadPath;

    private final Map<Long, String> checkStatusMap = new ConcurrentHashMap<>();
    private final ExecutorService checkExecutor = Executors.newFixedThreadPool(2);

    @Transactional
    public PlagiarismCheckResultDTO startPlagiarismCheck(PlagiarismCheckRequest request) {
        log.info("Starting plagiarism check for assignment: {}", request.getAssignmentId());

        Assignment assignment = assignmentRepository.findById(request.getAssignmentId())
                .orElseThrow(() -> new ResourceNotFoundException("作业不存在"));

        List<Submission> submissions;
        if (request.getSubmissionIds() != null && !request.getSubmissionIds().isEmpty()) {
            submissions = submissionRepository.findAllById(request.getSubmissionIds());
        } else {
            submissions = submissionRepository.findAll().stream()
                    .filter(s -> s.getAssignmentId().equals(request.getAssignmentId()))
                    .collect(Collectors.toList());
        }

        if (submissions.size() < 2) {
            throw new BusinessException("至少需要2份提交才能进行查重");
        }

        PlagiarismCheck check = new PlagiarismCheck();
        check.setAssignmentId(request.getAssignmentId());
        check.setCheckType(request.getCheckType() != null ? request.getCheckType() : "SAME_CLASS");
        check.setTotalSubmissions(submissions.size());
        check.setSimilarityThreshold(request.getSimilarityThreshold() != null ?
                request.getSimilarityThreshold() : 0.6);
        check = plagiarismCheckRepository.save(check);

        final Long checkId = check.getId();
        checkExecutor.submit(() -> {
            try {
                executePlagiarismCheck(checkId, submissions, request);
            } catch (Exception e) {
                log.error("Plagiarism check failed for checkId: {}", checkId, e);
                updateCheckStatus(checkId, "FAILED", e.getMessage());
            }
        });

        return getCheckResult(checkId);
    }

    @Transactional
    public void executePlagiarismCheck(Long checkId, List<Submission> submissions,
                                        PlagiarismCheckRequest request) {
        log.info("Executing plagiarism check: {}", checkId);

        PlagiarismCheck check = plagiarismCheckRepository.findById(checkId)
                .orElseThrow(() -> new ResourceNotFoundException("查重任务不存在"));
        check.setStatus("PROCESSING");
        plagiarismCheckRepository.save(check);

        double threshold = check.getSimilarityThreshold();
        int highRiskCount = 0;
        int mediumRiskCount = 0;
        int lowRiskCount = 0;
        int checkedCount = 0;

        Map<Long, String> extractedTextMap = new HashMap<>();
        Map<Long, User> userMap = new HashMap<>();

        for (Submission submission : submissions) {
            try {
                String text = extractSubmissionText(submission);
                extractedTextMap.put(submission.getId(), text);
                userMap.put(submission.getStudentId(),
                        userRepository.findById(submission.getStudentId()).orElse(null));
            } catch (Exception e) {
                log.warn("Failed to extract text for submission: {}", submission.getId(), e);
            }
        }

        List<Long> validIds = new ArrayList<>(extractedTextMap.keySet());

        for (int i = 0; i < validIds.size(); i++) {
            Long id1 = validIds.get(i);
            String text1 = extractedTextMap.get(id1);
            Submission submission1 = submissions.stream()
                    .filter(s -> s.getId().equals(id1))
                    .findFirst()
                    .orElse(null);

            if (submission1 == null) continue;

            for (int j = i + 1; j < validIds.size(); j++) {
                Long id2 = validIds.get(j);
                String text2 = extractedTextMap.get(id2);
                Submission submission2 = submissions.stream()
                        .filter(s -> s.getId().equals(id2))
                        .findFirst()
                        .orElse(null);

                if (submission2 == null) continue;

                double similarity = similarityCalculator.calculateCombinedSimilarity(text1, text2);
                String riskLevel = similarityCalculator.determineRiskLevel(similarity, threshold);

                if (!"NONE".equals(riskLevel)) {
                    PlagiarismResult result = new PlagiarismResult();
                    result.setCheckId(checkId);
                    result.setSubmissionId(id1);
                    result.setStudentId(submission1.getStudentId());
                    result.setComparedSubmissionId(id2);
                    result.setComparedStudentId(submission2.getStudentId());
                    result.setSimilarityScore(similarity);
                    result.setRiskLevel(riskLevel);
                    result.setSourceType("SAME_ASSIGNMENT");

                    List<SimilarSegmentDTO> segments = similarityCalculator
                            .findSimilarSegments(text1, text2, 0.5);
                    try {
                        result.setSimilarSegments(objectMapper.writeValueAsString(segments));
                    } catch (Exception e) {
                        log.warn("Failed to serialize similar segments", e);
                    }

                    if (text1.length() < 50000) {
                        result.setExtractedText(text1);
                    }
                    if (text2.length() < 50000) {
                        result.setComparedExtractedText(text2);
                    }

                    plagiarismResultRepository.save(result);

                    switch (riskLevel) {
                        case "HIGH" -> highRiskCount++;
                        case "MEDIUM" -> mediumRiskCount++;
                        case "LOW" -> lowRiskCount++;
                    }
                }
            }
            checkedCount++;
        }

        check.setStatus("COMPLETED");
        check.setCheckedCount(checkedCount);
        check.setHighRiskCount(highRiskCount);
        check.setMediumRiskCount(mediumRiskCount);
        check.setLowRiskCount(lowRiskCount);
        check.setEndTime(LocalDateTime.now());
        plagiarismCheckRepository.save(check);

        log.info("Plagiarism check completed: {}. High: {}, Medium: {}, Low: {}",
                checkId, highRiskCount, mediumRiskCount, lowRiskCount);
    }

    private String extractSubmissionText(Submission submission) throws Exception {
        String fileName = submission.getFileStorageName();
        Path filePath = Paths.get(uploadPath, fileName);
        File file = filePath.toFile();

        if (!file.exists()) {
            log.warn("File not found: {}", fileName);
            return "";
        }

        String fileExt = submission.getFileExt();
        if (fileExt == null) {
            fileExt = fileName.substring(fileName.lastIndexOf('.') + 1);
        }

        return textExtractorUtil.extractText(file, fileExt);
    }

    public PlagiarismCheckResultDTO getCheckResult(Long checkId) {
        PlagiarismCheck check = plagiarismCheckRepository.findById(checkId)
                .orElseThrow(() -> new ResourceNotFoundException("查重任务不存在"));

        PlagiarismCheckResultDTO result = new PlagiarismCheckResultDTO();
        result.setCheckId(check.getId());
        result.setAssignmentId(check.getAssignmentId());
        result.setCheckType(check.getCheckType());
        result.setStatus(check.getStatus());
        result.setTotalSubmissions(check.getTotalSubmissions());
        result.setCheckedCount(check.getCheckedCount());
        result.setHighRiskCount(check.getHighRiskCount());
        result.setMediumRiskCount(check.getMediumRiskCount());
        result.setLowRiskCount(check.getLowRiskCount());
        result.setSimilarityThreshold(check.getSimilarityThreshold());
        result.setStartTime(check.getStartTime());
        result.setEndTime(check.getEndTime());

        List<PlagiarismResult> results = plagiarismResultRepository
                .findByCheckIdOrderBySimilarityScoreDesc(checkId);

        List<PlagiarismResultDTO> resultDTOs = results.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());

        result.setResults(resultDTOs);
        return result;
    }

    public List<PlagiarismCheckResultDTO> getCheckHistory(Long assignmentId) {
        List<PlagiarismCheck> checks = plagiarismCheckRepository
                .findByAssignmentIdOrderByStartTimeDesc(assignmentId);

        return checks.stream()
                .map(check -> {
                    PlagiarismCheckResultDTO dto = new PlagiarismCheckResultDTO();
                    dto.setCheckId(check.getId());
                    dto.setAssignmentId(check.getAssignmentId());
                    dto.setCheckType(check.getCheckType());
                    dto.setStatus(check.getStatus());
                    dto.setTotalSubmissions(check.getTotalSubmissions());
                    dto.setCheckedCount(check.getCheckedCount());
                    dto.setHighRiskCount(check.getHighRiskCount());
                    dto.setMediumRiskCount(check.getMediumRiskCount());
                    dto.setLowRiskCount(check.getLowRiskCount());
                    dto.setSimilarityThreshold(check.getSimilarityThreshold());
                    dto.setStartTime(check.getStartTime());
                    dto.setEndTime(check.getEndTime());
                    return dto;
                })
                .collect(Collectors.toList());
    }

    public PlagiarismResultDTO getResultDetail(Long resultId) {
        PlagiarismResult result = plagiarismResultRepository.findById(resultId)
                .orElseThrow(() -> new ResourceNotFoundException("查重结果不存在"));
        return convertToDTO(result);
    }

    private PlagiarismResultDTO convertToDTO(PlagiarismResult result) {
        PlagiarismResultDTO dto = new PlagiarismResultDTO();
        dto.setId(result.getId());
        dto.setCheckId(result.getCheckId());
        dto.setSubmissionId(result.getSubmissionId());
        dto.setStudentId(result.getStudentId());
        dto.setComparedSubmissionId(result.getComparedSubmissionId());
        dto.setComparedStudentId(result.getComparedStudentId());
        dto.setSimilarityScore(result.getSimilarityScore());
        dto.setRiskLevel(result.getRiskLevel());
        dto.setCheckTime(result.getCheckTime());
        dto.setSourceType(result.getSourceType());
        dto.setExtractedText(result.getExtractedText());
        dto.setComparedExtractedText(result.getComparedExtractedText());

        User student1 = userRepository.findById(result.getStudentId()).orElse(null);
        if (student1 != null) {
            dto.setStudentName(student1.getName());
            dto.setStudentUsername(student1.getUsername());
        }

        if (result.getComparedStudentId() != null) {
            User student2 = userRepository.findById(result.getComparedStudentId()).orElse(null);
            if (student2 != null) {
                dto.setComparedStudentName(student2.getName());
                dto.setComparedStudentUsername(student2.getUsername());
            }
        }

        Submission submission = submissionRepository.findById(result.getSubmissionId()).orElse(null);
        if (submission != null) {
            dto.setFileOriginalName(submission.getFileOriginalName());
        }

        if (result.getSimilarSegments() != null) {
            try {
                List<SimilarSegmentDTO> segments = objectMapper.readValue(
                        result.getSimilarSegments(),
                        new TypeReference<List<SimilarSegmentDTO>>() {}
                );
                dto.setSimilarSegments(segments);
            } catch (Exception e) {
                log.warn("Failed to deserialize similar segments", e);
            }
        }

        return dto;
    }

    private void updateCheckStatus(Long checkId, String status, String errorMessage) {
        PlagiarismCheck check = plagiarismCheckRepository.findById(checkId).orElse(null);
        if (check != null) {
            check.setStatus(status);
            check.setErrorMessage(errorMessage);
            check.setEndTime(LocalDateTime.now());
            plagiarismCheckRepository.save(check);
        }
    }

    @Transactional
    public void deleteCheck(Long checkId) {
        plagiarismResultRepository.deleteByCheckId(checkId);
        plagiarismCheckRepository.deleteById(checkId);
    }

    public Map<String, Object> getStatistics(Long assignmentId) {
        Map<String, Object> stats = new HashMap<>();

        List<PlagiarismCheck> completedChecks = plagiarismCheckRepository
                .findCompletedByAssignmentId(assignmentId);

        if (!completedChecks.isEmpty()) {
            PlagiarismCheck latestCheck = completedChecks.get(0);
            stats.put("lastCheckTime", latestCheck.getEndTime());
            stats.put("totalChecked", latestCheck.getCheckedCount());
            stats.put("highRiskCount", latestCheck.getHighRiskCount());
            stats.put("mediumRiskCount", latestCheck.getMediumRiskCount());
            stats.put("lowRiskCount", latestCheck.getLowRiskCount());

            int total = latestCheck.getHighRiskCount() + latestCheck.getMediumRiskCount() + latestCheck.getLowRiskCount();
            if (total > 0) {
                stats.put("highRiskRate", String.format("%.1f%%",
                        (double) latestCheck.getHighRiskCount() / total * 100));
            }
        }

        stats.put("totalChecks", completedChecks.size());
        return stats;
    }
}
