package com.homework.service;

import com.homework.dto.*;
import com.homework.entity.Assignment;
import com.homework.entity.Class;
import com.homework.entity.Grade;
import com.homework.entity.Submission;
import com.homework.entity.User;
import com.homework.exception.ResourceNotFoundException;
import com.homework.repository.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.File;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
public class AdminService {

    private static final Long DEFAULT_ASSIGNMENT_ID = 1L;
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final DateTimeFormatter DATE_ONLY_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter MONTH_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM");

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private SubmissionRepository submissionRepository;

    @Autowired
    private AssignmentRepository assignmentRepository;

    @Autowired
    private GradeRepository gradeRepository;

    @Autowired
    private ClassRepository classRepository;

    @Value("${file.upload.path}")
    private String uploadPath;

    public ClassStatusResponse getClassStatus() {
        log.info("Fetching class submission status");

        Assignment assignment = assignmentRepository.findById(DEFAULT_ASSIGNMENT_ID)
                .orElseThrow(() -> new ResourceNotFoundException("作业不存在"));

        List<User> allStudents = userRepository.findByClassIdAndRole(1L, "ROLE_STUDENT");
        List<Long> submittedStudentIds = submissionRepository.findDistinctStudentIdsByAssignmentId(DEFAULT_ASSIGNMENT_ID);

        Map<Long, Submission> latestSubmissions = submittedStudentIds.stream()
                .collect(Collectors.toMap(
                        studentId -> studentId,
                        studentId -> submissionRepository.findLatestByStudentIdAndAssignmentId(studentId, DEFAULT_ASSIGNMENT_ID).orElse(null)
                ));

        Map<Long, Integer> submitCounts = submittedStudentIds.stream()
                .collect(Collectors.toMap(
                        studentId -> studentId,
                        studentId -> submissionRepository.countByStudentIdAndAssignmentId(studentId, DEFAULT_ASSIGNMENT_ID)
                ));

        List<StudentSubmissionStatus> submitted = new ArrayList<>();
        List<StudentSubmissionStatus> notSubmitted = new ArrayList<>();

        for (User student : allStudents) {
            StudentSubmissionStatus status = new StudentSubmissionStatus();
            status.setStudentId(student.getId());
            status.setStudentName(student.getName());
            status.setUsername(student.getUsername());
            status.setMaxSubmitTimes(assignment.getMaxSubmitTimes());

            if (submittedStudentIds.contains(student.getId())) {
                status.setHasSubmitted(true);
                Submission latest = latestSubmissions.get(student.getId());
                if (latest != null) {
                    status.setLatestSubmitTime(latest.getSubmitTime().format(DATE_FORMATTER));
                }
                status.setSubmitCount(submitCounts.get(student.getId()));
                submitted.add(status);
            } else {
                status.setHasSubmitted(false);
                status.setSubmitCount(0);
                notSubmitted.add(status);
            }
        }

        log.info("Class status: {} submitted, {} not submitted", submitted.size(), notSubmitted.size());
        return new ClassStatusResponse(submitted, notSubmitted);
    }

    public List<SubmissionInfo> getStudentHistory(Long studentId) {
        log.info("Fetching submission history for student ID: {}", studentId);

        User student = userRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("学生不存在"));

        return submissionRepository.findByStudentIdAndAssignmentIdOrderBySubmitTimeDesc(studentId, DEFAULT_ASSIGNMENT_ID)
                .stream()
                .map(this::convertToSubmissionInfo)
                .collect(Collectors.toList());
    }

    public File getStudentLatestFile(Long studentId) {
        log.info("Fetching latest file for student ID: {}", studentId);

        User student = userRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("学生不存在"));

        Submission submission = submissionRepository.findLatestByStudentIdAndAssignmentId(studentId, DEFAULT_ASSIGNMENT_ID)
                .orElseThrow(() -> new ResourceNotFoundException("该学生未提交作业"));

        return getSubmissionFile(submission);
    }

    public String getStudentLatestFileName(Long studentId) {
        Submission submission = submissionRepository.findLatestByStudentIdAndAssignmentId(studentId, DEFAULT_ASSIGNMENT_ID)
                .orElseThrow(() -> new ResourceNotFoundException("该学生未提交作业"));
        return submission.getFileOriginalName();
    }

    private File getSubmissionFile(Submission submission) {
        validateFileName(submission.getFileStorageName());
        Path filePath = Paths.get(uploadPath, submission.getFileStorageName());
        File file = filePath.toFile();
        if (!file.exists()) {
            log.error("File not found: {}", filePath);
            throw new ResourceNotFoundException("文件不存在");
        }
        return file;
    }

    private void validateFileName(String fileName) {
        if (fileName.contains("..") || fileName.contains("/") || fileName.contains("\\")) {
            log.error("Security: Path traversal attempt detected in filename: {}", fileName);
            throw new ResourceNotFoundException("非法的文件名");
        }
    }

    private SubmissionInfo convertToSubmissionInfo(Submission submission) {
        return new SubmissionInfo(
                submission.getId(),
                submission.getSubmitCount(),
                submission.getFileOriginalName(),
                submission.getFileSize(),
                submission.getFileExt(),
                submission.getSubmitTime().format(DATE_FORMATTER),
                submission.getStudentId(),
                submission.getConvertedPdfName(),
                submission.getConvertStatus()
        );
    }

    public OverviewStatistics getOverviewStatistics(LocalDateTime startTime, LocalDateTime endTime) {
        log.info("Fetching overview statistics from {} to {}", startTime, endTime);

        if (startTime == null) {
            startTime = LocalDateTime.now().minusMonths(1);
        }
        if (endTime == null) {
            endTime = LocalDateTime.now();
        }

        Long totalStudents = userRepository.countByRole("ROLE_STUDENT");
        Long totalAssignments = assignmentRepository.count();
        Long totalSubmissions = submissionRepository.countBySubmitTimeBetween(startTime, endTime);
        
        Long totalSubmissionsAllTime = submissionRepository.count();
        Long totalPossibleSubmissions = totalStudents * totalAssignments;
        BigDecimal averageSubmissionRate = totalPossibleSubmissions > 0 
                ? BigDecimal.valueOf(totalSubmissionsAllTime * 100.0 / totalPossibleSubmissions).setScale(2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;

        Long gradedCount = gradeRepository.count();
        BigDecimal avgScore = gradeRepository.findAverageScoreByAssignmentId(DEFAULT_ASSIGNMENT_ID);
        if (avgScore == null) {
            avgScore = BigDecimal.ZERO;
        }

        return new OverviewStatistics(
                totalStudents,
                totalAssignments,
                totalSubmissions,
                averageSubmissionRate,
                gradedCount,
                avgScore.setScale(2, RoundingMode.HALF_UP)
        );
    }

    public List<TrendData> getSubmissionTrend(String granularity, LocalDateTime startTime, LocalDateTime endTime) {
        log.info("Fetching submission trend with granularity {} from {} to {}", granularity, startTime, endTime);

        Map<String, Long> submissionCounts = new LinkedHashMap<>();
        Map<String, Long> studentCounts = new LinkedHashMap<>();

        ChronoUnit unit = "month".equals(granularity) ? ChronoUnit.MONTHS : 
                          "week".equals(granularity) ? ChronoUnit.WEEKS : ChronoUnit.DAYS;
        DateTimeFormatter formatter = "month".equals(granularity) ? MONTH_FORMATTER : DATE_ONLY_FORMATTER;

        LocalDateTime current = startTime.truncatedTo(java.time.temporal.ChronoUnit.DAYS);
        while (!current.isAfter(endTime)) {
            String key = current.format(formatter);
            LocalDateTime periodEnd = current.plus(1, unit);
            
            Long submissionCount = submissionRepository.countBySubmitTimeBetween(current, periodEnd);
            Long studentCount = submissionRepository.countDistinctStudentsBySubmitTimeBetween(current, periodEnd);
            
            submissionCounts.put(key, submissionCount);
            studentCounts.put(key, studentCount);
            
            current = periodEnd;
        }

        return submissionCounts.entrySet().stream()
                .map(entry -> new TrendData(
                        entry.getKey(),
                        entry.getValue(),
                        studentCounts.get(entry.getKey())
                ))
                .collect(Collectors.toList());
    }

    public List<ClassRanking> getClassRanking(String sortBy) {
        log.info("Fetching class ranking sorted by {}", sortBy);

        List<Class> classes = classRepository.findAll();
        List<ClassRanking> rankings = new ArrayList<>();

        for (Class clazz : classes) {
            Long studentCount = userRepository.countByClassId(clazz.getId());
            List<Long> studentIds = userRepository.findByClassIdAndRole(clazz.getId(), "ROLE_STUDENT")
                    .stream().map(User::getId).collect(Collectors.toList());
            
            Long submissionCount = 0L;
            BigDecimal totalScore = BigDecimal.ZERO;
            int gradedCount = 0;

            for (Long studentId : studentIds) {
                submissionCount += submissionRepository.countByStudentIdAndAssignmentId(studentId, DEFAULT_ASSIGNMENT_ID);
                BigDecimal avgScore = gradeRepository.findAverageScoreByStudentId(studentId);
                if (avgScore != null) {
                    totalScore = totalScore.add(avgScore);
                    gradedCount++;
                }
            }

            BigDecimal submissionRate = studentCount > 0 
                    ? BigDecimal.valueOf(submissionCount * 100.0 / (studentCount * 3)).setScale(2, RoundingMode.HALF_UP)
                    : BigDecimal.ZERO;
            BigDecimal averageScore = gradedCount > 0 
                    ? totalScore.divide(BigDecimal.valueOf(gradedCount), 2, RoundingMode.HALF_UP)
                    : BigDecimal.ZERO;

            rankings.add(new ClassRanking(
                    clazz.getId(),
                    clazz.getName(),
                    studentCount,
                    submissionCount,
                    submissionRate,
                    averageScore,
                    0
            ));
        }

        if ("averageScore".equals(sortBy)) {
            rankings.sort((a, b) -> b.getAverageScore().compareTo(a.getAverageScore()));
        } else {
            rankings.sort((a, b) -> b.getSubmissionRate().compareTo(a.getSubmissionRate()));
        }

        for (int i = 0; i < rankings.size(); i++) {
            rankings.get(i).setRank(i + 1);
        }

        return rankings;
    }

    public StudentProfile getStudentProfile(Long studentId) {
        log.info("Fetching student profile for ID: {}", studentId);

        User student = userRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("学生不存在"));

        Class clazz = classRepository.findById(student.getClassId()).orElse(null);
        String className = clazz != null ? clazz.getName() : "未知班级";

        List<Submission> submissions = submissionRepository.findByStudentIdOrderBySubmitTimeDesc(studentId);
        Long totalSubmissions = (long) submissions.size();
        Long assignmentCount = assignmentRepository.count();
        
        BigDecimal submissionRate = assignmentCount > 0 
                ? BigDecimal.valueOf(Math.min(totalSubmissions * 100.0 / (assignmentCount * 3), 100)).setScale(2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;

        BigDecimal averageScore = gradeRepository.findAverageScoreByStudentId(studentId);
        if (averageScore == null) {
            averageScore = BigDecimal.ZERO;
        }

        int activityScore = calculateActivityScore(submissions);

        List<StudentProfile.SubmissionRecord> submissionHistory = submissions.stream()
                .map(submission -> {
                    Assignment assignment = assignmentRepository.findById(submission.getAssignmentId()).orElse(null);
                    List<Grade> grades = gradeRepository.findByAssignmentIdAndStudentId(submission.getAssignmentId(), studentId);
                    BigDecimal score = grades.isEmpty() ? null : grades.get(0).getScore();
                    
                    return new StudentProfile.SubmissionRecord(
                            submission.getAssignmentId(),
                            assignment != null ? assignment.getTitle() : "未知作业",
                            submission.getSubmitTime().format(DATE_FORMATTER),
                            submission.getSubmitCount(),
                            score
                    );
                })
                .collect(Collectors.toList());

        List<Grade> grades = gradeRepository.findByStudentIdAndDimensionIdIsNullOrderByCreateTimeDesc(studentId);
        List<StudentProfile.ScoreTrend> scoreTrend = grades.stream()
                .map(grade -> new StudentProfile.ScoreTrend(
                        grade.getCreateTime().format(DATE_ONLY_FORMATTER),
                        grade.getScore()
                ))
                .collect(Collectors.toList());

        return new StudentProfile(
                studentId,
                student.getUsername(),
                student.getName(),
                className,
                totalSubmissions,
                assignmentCount,
                submissionRate,
                averageScore.setScale(2, RoundingMode.HALF_UP),
                activityScore,
                submissionHistory,
                scoreTrend
        );
    }

    private int calculateActivityScore(List<Submission> submissions) {
        if (submissions.isEmpty()) return 0;
        
        int baseScore = Math.min(submissions.size() * 10, 60);
        int recentBonus = 0;
        
        LocalDateTime oneWeekAgo = LocalDateTime.now().minusWeeks(1);
        for (Submission submission : submissions) {
            if (submission.getSubmitTime().isAfter(oneWeekAgo)) {
                recentBonus += 8;
            }
        }
        
        return Math.min(baseScore + recentBonus, 100);
    }

    public AssignmentAnalysis getAssignmentAnalysis(Long assignmentId) {
        log.info("Fetching assignment analysis for ID: {}", assignmentId);

        Assignment assignment = assignmentRepository.findById(assignmentId)
                .orElseThrow(() -> new ResourceNotFoundException("作业不存在"));

        Long totalStudents = userRepository.countByRole("ROLE_STUDENT");
        List<Long> submittedStudentIds = submissionRepository.findDistinctStudentIdsByAssignmentId(assignmentId);
        Long submittedCount = (long) submittedStudentIds.size();
        
        List<Grade> grades = gradeRepository.findOverallGradesByAssignmentId(assignmentId);
        Long gradedCount = (long) grades.size();

        BigDecimal submissionRate = totalStudents > 0 
                ? BigDecimal.valueOf(submittedCount * 100.0 / totalStudents).setScale(2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;

        BigDecimal averageScore = gradeRepository.findAverageScoreByAssignmentId(assignmentId);
        BigDecimal highestScore = gradeRepository.findMaxScoreByAssignmentId(assignmentId);
        BigDecimal lowestScore = gradeRepository.findMinScoreByAssignmentId(assignmentId);

        if (averageScore == null) averageScore = BigDecimal.ZERO;
        if (highestScore == null) highestScore = BigDecimal.ZERO;
        if (lowestScore == null) lowestScore = BigDecimal.ZERO;

        List<AssignmentAnalysis.TimeDistribution> timeDistribution = calculateTimeDistribution(assignmentId, assignment);
        List<AssignmentAnalysis.ScoreDistribution> scoreDistribution = calculateScoreDistribution(grades);

        return new AssignmentAnalysis(
                assignmentId,
                assignment.getTitle(),
                totalStudents,
                submittedCount,
                gradedCount,
                submissionRate,
                averageScore.setScale(2, RoundingMode.HALF_UP),
                highestScore.setScale(2, RoundingMode.HALF_UP),
                lowestScore.setScale(2, RoundingMode.HALF_UP),
                timeDistribution,
                scoreDistribution
        );
    }

    private List<AssignmentAnalysis.TimeDistribution> calculateTimeDistribution(Long assignmentId, Assignment assignment) {
        List<Submission> submissions = submissionRepository.findHistoryByStudentIdAndAssignmentId(1L, assignmentId);
        
        Map<String, Long> distribution = new LinkedHashMap<>();
        distribution.put("提前3天以上", 0L);
        distribution.put("提前1-3天", 0L);
        distribution.put("最后1天", 0L);
        distribution.put("延期提交", 0L);

        LocalDateTime deadline = assignment.getDeadline();
        for (Submission submission : submissions) {
            LocalDateTime submitTime = submission.getSubmitTime();
            long daysBeforeDeadline = ChronoUnit.DAYS.between(submitTime, deadline);
            
            if (daysBeforeDeadline >= 3) {
                distribution.put("提前3天以上", distribution.get("提前3天以上") + 1);
            } else if (daysBeforeDeadline >= 1) {
                distribution.put("提前1-3天", distribution.get("提前1-3天") + 1);
            } else if (daysBeforeDeadline >= 0) {
                distribution.put("最后1天", distribution.get("最后1天") + 1);
            } else {
                distribution.put("延期提交", distribution.get("延期提交") + 1);
            }
        }

        return distribution.entrySet().stream()
                .map(entry -> new AssignmentAnalysis.TimeDistribution(entry.getKey(), entry.getValue()))
                .collect(Collectors.toList());
    }

    private List<AssignmentAnalysis.ScoreDistribution> calculateScoreDistribution(List<Grade> grades) {
        Map<String, Long> distribution = new LinkedHashMap<>();
        distribution.put("90-100分", 0L);
        distribution.put("80-89分", 0L);
        distribution.put("70-79分", 0L);
        distribution.put("60-69分", 0L);
        distribution.put("60分以下", 0L);

        for (Grade grade : grades) {
            BigDecimal score = grade.getScore();
            int scoreInt = score.intValue();
            
            if (scoreInt >= 90) {
                distribution.put("90-100分", distribution.get("90-100分") + 1);
            } else if (scoreInt >= 80) {
                distribution.put("80-89分", distribution.get("80-89分") + 1);
            } else if (scoreInt >= 70) {
                distribution.put("70-79分", distribution.get("70-79分") + 1);
            } else if (scoreInt >= 60) {
                distribution.put("60-69分", distribution.get("60-69分") + 1);
            } else {
                distribution.put("60分以下", distribution.get("60分以下") + 1);
            }
        }

        return distribution.entrySet().stream()
                .map(entry -> new AssignmentAnalysis.ScoreDistribution(entry.getKey(), entry.getValue()))
                .collect(Collectors.toList());
    }

    public List<StudentProfile.StudentSummary> getStudentList() {
        log.info("Fetching student list");

        List<User> students = userRepository.findByRole("ROLE_STUDENT");
        Map<Long, Class> classMap = classRepository.findAll().stream()
                .collect(Collectors.toMap(Class::getId, c -> c));

        return students.stream()
                .map(student -> {
                    Class clazz = classMap.get(student.getClassId());
                    String className = clazz != null ? clazz.getName() : "未知班级";
                    
                    List<Submission> submissions = submissionRepository.findByStudentIdAndAssignmentIdOrderBySubmitTimeDesc(student.getId(), DEFAULT_ASSIGNMENT_ID);
                    BigDecimal submissionRate = !submissions.isEmpty() 
                            ? BigDecimal.valueOf(Math.min(submissions.size() * 100.0 / 3, 100)).setScale(2, RoundingMode.HALF_UP)
                            : BigDecimal.ZERO;

                    BigDecimal averageScore = gradeRepository.findAverageScoreByStudentId(student.getId());
                    if (averageScore == null) {
                        averageScore = BigDecimal.ZERO;
                    }

                    return new StudentProfile.StudentSummary(
                            student.getId(),
                            student.getUsername(),
                            student.getName(),
                            className,
                            submissionRate,
                            averageScore.setScale(2, RoundingMode.HALF_UP)
                    );
                })
                .collect(Collectors.toList());
    }
}
