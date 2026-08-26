package com.homework.service;

import com.homework.dto.*;
import com.homework.entity.*;
import com.homework.exception.*;
import com.homework.repository.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
public class GradeService {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Autowired
    private GradeRepository gradeRepository;

    @Autowired
    private GradeDimensionRepository gradeDimensionRepository;

    @Autowired
    private GradeHistoryRepository gradeHistoryRepository;

    @Autowired
    private CommentTemplateRepository commentTemplateRepository;

    @Autowired
    private SubmissionRepository submissionRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private AssignmentRepository assignmentRepository;

    @Autowired
    private ClassManagementService classManagementService;

    @Transactional
    public void gradeSubmission(String graderUsername, GradeCreateDTO gradeCreateDTO) {
        log.info("Grader {} grading submission: {}", graderUsername, gradeCreateDTO.getSubmissionId());

        User grader = findUserByUsername(graderUsername);
        validateAdminRole(grader);

        Submission submission = submissionRepository.findById(gradeCreateDTO.getSubmissionId())
                .orElseThrow(() -> new ResourceNotFoundException("提交记录不存在"));

        List<GradeDimension> dimensions = gradeDimensionRepository.findByAssignmentId(gradeCreateDTO.getAssignmentId());

        if (gradeCreateDTO.getDimensionGrades() != null && !gradeCreateDTO.getDimensionGrades().isEmpty()) {
            for (DimensionGradeDTO dimensionGrade : gradeCreateDTO.getDimensionGrades()) {
                GradeDimension dimension = gradeDimensionRepository.findById(dimensionGrade.getDimensionId())
                        .orElseThrow(() -> new ResourceNotFoundException("评分维度不存在"));

                if (dimensionGrade.getScore().compareTo(BigDecimal.ZERO) < 0 || 
                    dimensionGrade.getScore().compareTo(dimension.getMaxScore()) > 0) {
                    throw new BusinessException("分数超出范围：" + dimension.getName());
                }

                Optional<Grade> existingGrade = gradeRepository.findBySubmissionIdAndDimensionId(
                        gradeCreateDTO.getSubmissionId(), dimensionGrade.getDimensionId());

                if (existingGrade.isPresent()) {
                    Grade grade = existingGrade.get();
                    saveGradeHistory(grade, grader.getId());
                    grade.setScore(dimensionGrade.getScore());
                    grade.setComment(dimensionGrade.getComment());
                    grade.setGraderId(grader.getId());
                    gradeRepository.save(grade);
                } else {
                    Grade grade = new Grade();
                    grade.setSubmissionId(gradeCreateDTO.getSubmissionId());
                    grade.setAssignmentId(gradeCreateDTO.getAssignmentId());
                    grade.setStudentId(gradeCreateDTO.getStudentId());
                    grade.setGraderId(grader.getId());
                    grade.setDimensionId(dimensionGrade.getDimensionId());
                    grade.setScore(dimensionGrade.getScore());
                    grade.setComment(dimensionGrade.getComment());
                    grade.setGradeType(gradeCreateDTO.getGradeType() != null ? gradeCreateDTO.getGradeType() : "PERCENTAGE");
                    gradeRepository.save(grade);
                }
            }
        }

        if (gradeCreateDTO.getOverallScore() != null) {
            Optional<Grade> existingOverallGrade = gradeRepository.findBySubmissionIdAndDimensionId(
                    gradeCreateDTO.getSubmissionId(), null);

            String gradeLevel = calculateGradeLevel(gradeCreateDTO.getOverallScore(), gradeCreateDTO.getGradeType());

            if (existingOverallGrade.isPresent()) {
                Grade grade = existingOverallGrade.get();
                saveGradeHistory(grade, grader.getId());
                grade.setScore(gradeCreateDTO.getOverallScore());
                grade.setComment(gradeCreateDTO.getOverallComment());
                grade.setGradeLevel(gradeLevel);
                grade.setGraderId(grader.getId());
                gradeRepository.save(grade);
            } else {
                Grade grade = new Grade();
                grade.setSubmissionId(gradeCreateDTO.getSubmissionId());
                grade.setAssignmentId(gradeCreateDTO.getAssignmentId());
                grade.setStudentId(gradeCreateDTO.getStudentId());
                grade.setGraderId(grader.getId());
                grade.setScore(gradeCreateDTO.getOverallScore());
                grade.setComment(gradeCreateDTO.getOverallComment());
                grade.setGradeType(gradeCreateDTO.getGradeType() != null ? gradeCreateDTO.getGradeType() : "PERCENTAGE");
                grade.setGradeLevel(gradeLevel);
                gradeRepository.save(grade);
            }
        }

        log.info("Successfully graded submission: {}", gradeCreateDTO.getSubmissionId());
    }

    public GradeDetailDTO getGradeDetail(Long submissionId) {
        log.debug("Fetching grade detail for submission: {}", submissionId);

        Submission submission = submissionRepository.findById(submissionId)
                .orElseThrow(() -> new ResourceNotFoundException("提交记录不存在"));

        User student = userRepository.findById(submission.getStudentId())
                .orElseThrow(() -> new ResourceNotFoundException("学生不存在"));

        Assignment assignment = assignmentRepository.findById(submission.getAssignmentId())
                .orElseThrow(() -> new ResourceNotFoundException("作业不存在"));

        List<Grade> grades = gradeRepository.findBySubmissionId(submissionId);

        Grade overallGrade = grades.stream()
                .filter(g -> g.getDimensionId() == null)
                .findFirst()
                .orElse(null);

        List<Grade> dimensionGrades = grades.stream()
                .filter(g -> g.getDimensionId() != null)
                .collect(Collectors.toList());

        List<DimensionGradeDetailDTO> dimensionGradeDetails = new ArrayList<>();
        for (Grade dimensionGrade : dimensionGrades) {
            GradeDimension dimension = gradeDimensionRepository.findById(dimensionGrade.getDimensionId()).orElse(null);
            if (dimension != null) {
                dimensionGradeDetails.add(new DimensionGradeDetailDTO(
                        dimension.getId(),
                        dimension.getName(),
                        dimensionGrade.getScore(),
                        dimension.getMaxScore(),
                        dimension.getWeight(),
                        dimensionGrade.getComment()
                ));
            }
        }

        String graderName = null;
        if (overallGrade != null) {
            User grader = userRepository.findById(overallGrade.getGraderId()).orElse(null);
            if (grader != null) {
                graderName = grader.getName();
            }
        }

        return new GradeDetailDTO(
                overallGrade != null ? overallGrade.getId() : null,
                submissionId,
                submission.getAssignmentId(),
                assignment.getTitle(),
                student.getId(),
                student.getName(),
                student.getUsername(),
                overallGrade != null ? overallGrade.getGraderId() : null,
                graderName,
                overallGrade != null ? overallGrade.getScore() : null,
                overallGrade != null ? overallGrade.getGradeLevel() : null,
                overallGrade != null ? overallGrade.getGradeType() : null,
                overallGrade != null ? overallGrade.getComment() : null,
                dimensionGradeDetails,
                overallGrade != null ? overallGrade.getCreateTime() : null,
                overallGrade != null ? overallGrade.getUpdateTime() : null
        );
    }

    public List<SubmissionWithGradeDTO> getSubmissionsWithGradeStatus(Long assignmentId) {
        log.debug("Fetching submissions with grade status for assignment: {}", assignmentId);

        List<Submission> submissions = submissionRepository.findByAssignmentId(assignmentId);

        List<SubmissionWithGradeDTO> result = new ArrayList<>();
        for (Submission submission : submissions) {
            User student = userRepository.findById(submission.getStudentId()).orElse(null);
            if (student == null) continue;

            ClassDetailDTO classDetail = classManagementService.getClassDetailByStudentId(student.getId());
            String className = classDetail != null ? classDetail.getClassName() : null;

            List<Grade> grades = gradeRepository.findBySubmissionId(submission.getId());
            Grade overallGrade = grades.stream()
                    .filter(g -> g.getDimensionId() == null)
                    .findFirst()
                    .orElse(null);

            SubmissionWithGradeDTO dto = new SubmissionWithGradeDTO(
                    submission.getId(),
                    submission.getAssignmentId(),
                    student.getId(),
                    student.getName(),
                    student.getUsername(),
                    className,
                    submission.getSubmitCount(),
                    submission.getSubmitTime().format(DATE_FORMATTER),
                    submission.getFileOriginalName(),
                    submission.getFileSize(),
                    overallGrade != null,
                    overallGrade != null ? overallGrade.getScore() : null
            );
            result.add(dto);
        }

        return result;
    }

    public GradeStatisticsDTO getGradeStatistics(Long assignmentId) {
        log.debug("Fetching grade statistics for assignment: {}", assignmentId);

        Assignment assignment = assignmentRepository.findById(assignmentId)
                .orElseThrow(() -> new ResourceNotFoundException("作业不存在"));

        List<Grade> overallGrades = gradeRepository.findOverallGradesByAssignmentId(assignmentId);
        List<GradeDimension> dimensions = gradeDimensionRepository.findByAssignmentId(assignmentId);

        int totalStudents = getTotalStudentsCount();
        int gradedCount = overallGrades.size();

        if (overallGrades.isEmpty()) {
            return new GradeStatisticsDTO(
                    assignmentId,
                    assignment.getTitle(),
                    totalStudents,
                    0,
                    totalStudents,
                    BigDecimal.ZERO,
                    BigDecimal.ZERO,
                    BigDecimal.ZERO,
                    BigDecimal.ZERO,
                    new ArrayList<>(),
                    new HashMap<>(),
                    new ArrayList<>()
            );
        }

        List<BigDecimal> scores = overallGrades.stream()
                .map(Grade::getScore)
                .collect(Collectors.toList());

        BigDecimal averageScore = calculateAverage(scores);
        BigDecimal highestScore = scores.stream().max(BigDecimal::compareTo).orElse(BigDecimal.ZERO);
        BigDecimal lowestScore = scores.stream().min(BigDecimal::compareTo).orElse(BigDecimal.ZERO);

        long passCount = scores.stream().filter(s -> s.compareTo(new BigDecimal("60")) >= 0).count();
        BigDecimal passRate = new BigDecimal(passCount).divide(new BigDecimal(scores.size()), 4, RoundingMode.HALF_UP)
                .multiply(new BigDecimal("100"));

        List<ScoreDistributionDTO> scoreDistribution = calculateScoreDistribution(scores);
        Map<String, Integer> gradeLevelDistribution = calculateGradeLevelDistribution(overallGrades);
        List<DimensionStatisticsDTO> dimensionStatistics = calculateDimensionStatistics(assignmentId, dimensions);

        return new GradeStatisticsDTO(
                assignmentId,
                assignment.getTitle(),
                totalStudents,
                gradedCount,
                totalStudents - gradedCount,
                averageScore,
                highestScore,
                lowestScore,
                passRate,
                scoreDistribution,
                gradeLevelDistribution,
                dimensionStatistics
        );
    }

    public byte[] exportGradesToExcel(Long assignmentId) throws IOException {
        log.info("Exporting grades to Excel for assignment: {}", assignmentId);

        GradeStatisticsDTO statistics = getGradeStatistics(assignmentId);
        List<SubmissionWithGradeDTO> submissions = getSubmissionsWithGradeStatus(assignmentId);
        List<GradeDimension> dimensions = gradeDimensionRepository.findByAssignmentId(assignmentId);

        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        OutputStreamWriter writer = new OutputStreamWriter(outputStream, StandardCharsets.UTF_8);

        writer.write('\ufeff');
        writer.write("学号,姓名,班级,提交次数,提交时间,总分,等级,");
        for (GradeDimension dimension : dimensions) {
            writer.write(dimension.getName() + ",");
        }
        writer.write("评语\n");

        for (SubmissionWithGradeDTO submission : submissions) {
            GradeDetailDTO gradeDetail = getGradeDetail(submission.getSubmissionId());

            writer.write(submission.getStudentUsername() + ",");
            writer.write(submission.getStudentName() + ",");
            writer.write(submission.getClassName() != null ? submission.getClassName() : "" + ",");
            writer.write(submission.getSubmitCount() + ",");
            writer.write(submission.getSubmitTime() + ",");
            writer.write(gradeDetail.getOverallScore() != null ? gradeDetail.getOverallScore().toString() : "" + ",");
            writer.write(gradeDetail.getGradeLevel() != null ? gradeDetail.getGradeLevel() : "" + ",");

            for (GradeDimension dimension : dimensions) {
                DimensionGradeDetailDTO dimensionGrade = gradeDetail.getDimensionGrades().stream()
                        .filter(d -> d.getDimensionId().equals(dimension.getId()))
                        .findFirst()
                        .orElse(null);
                writer.write(dimensionGrade != null && dimensionGrade.getScore() != null ? 
                        dimensionGrade.getScore().toString() : "" + ",");
            }

            writer.write(gradeDetail.getOverallComment() != null ? gradeDetail.getOverallComment().replace(",", "，") : "");
            writer.write("\n");
        }

        writer.flush();
        return outputStream.toByteArray();
    }

    public List<GradeDimensionDTO> getGradeDimensions(Long assignmentId) {
        log.debug("Fetching grade dimensions for assignment: {}", assignmentId);
        return gradeDimensionRepository.findByAssignmentId(assignmentId).stream()
                .map(this::convertToDimensionDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public GradeDimensionDTO createGradeDimension(String username, GradeDimensionDTO dto) {
        log.info("User {} creating grade dimension for assignment: {}", username, dto.getAssignmentId());
        validateAdminRole(findUserByUsername(username));

        GradeDimension dimension = new GradeDimension();
        dimension.setAssignmentId(dto.getAssignmentId());
        dimension.setName(dto.getName());
        dimension.setDescription(dto.getDescription());
        dimension.setWeight(dto.getWeight() != null ? dto.getWeight() : BigDecimal.ONE);
        dimension.setMaxScore(dto.getMaxScore() != null ? dto.getMaxScore() : new BigDecimal("100"));

        dimension = gradeDimensionRepository.save(dimension);
        return convertToDimensionDTO(dimension);
    }

    @Transactional
    public void deleteGradeDimension(String username, Long dimensionId) {
        log.info("User {} deleting grade dimension: {}", username, dimensionId);
        validateAdminRole(findUserByUsername(username));
        gradeDimensionRepository.deleteById(dimensionId);
    }

    public List<CommentTemplateDTO> getCommentTemplates(Long assignmentId, Long dimensionId) {
        log.debug("Fetching comment templates for assignment: {}, dimension: {}", assignmentId, dimensionId);

        List<CommentTemplate> templates;
        if (dimensionId != null) {
            templates = commentTemplateRepository.findByAssignmentIdAndDimensionId(assignmentId, dimensionId);
        } else if (assignmentId != null) {
            templates = commentTemplateRepository.findByAssignmentId(assignmentId);
        } else {
            templates = commentTemplateRepository.findAll();
        }

        return templates.stream()
                .map(this::convertToTemplateDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public CommentTemplateDTO createCommentTemplate(String username, CommentTemplateDTO dto) {
        log.info("User {} creating comment template", username);
        validateAdminRole(findUserByUsername(username));

        CommentTemplate template = new CommentTemplate();
        template.setAssignmentId(dto.getAssignmentId());
        template.setDimensionId(dto.getDimensionId());
        template.setTitle(dto.getTitle());
        template.setContent(dto.getContent());
        template.setScoreMin(dto.getScoreMin());
        template.setScoreMax(dto.getScoreMax());

        template = commentTemplateRepository.save(template);
        return convertToTemplateDTO(template);
    }

    @Transactional
    public void deleteCommentTemplate(String username, Long templateId) {
        log.info("User {} deleting comment template: {}", username, templateId);
        validateAdminRole(findUserByUsername(username));
        commentTemplateRepository.deleteById(templateId);
    }

    public List<GradeDetailDTO> getStudentGrades(String username) {
        log.debug("Fetching grades for student: {}", username);
        User student = findUserByUsername(username);

        List<Grade> overallGrades = gradeRepository.findAll().stream()
                .filter(g -> g.getStudentId().equals(student.getId()) && g.getDimensionId() == null)
                .collect(Collectors.toList());

        List<GradeDetailDTO> result = new ArrayList<>();
        for (Grade grade : overallGrades) {
            result.add(getGradeDetail(grade.getSubmissionId()));
        }
        return result;
    }

    private User findUserByUsername(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new UserNotFoundException("用户不存在"));
    }

    private void validateAdminRole(User user) {
        if (!"ROLE_ADMIN".equals(user.getRole())) {
            throw new PermissionDeniedException("只有管理员可以进行此操作");
        }
    }

    private String calculateGradeLevel(BigDecimal score, String gradeType) {
        if (score == null) return null;

        if ("LEVEL".equals(gradeType)) {
            if (score.compareTo(new BigDecimal("90")) >= 0) return "A";
            if (score.compareTo(new BigDecimal("80")) >= 0) return "B";
            if (score.compareTo(new BigDecimal("70")) >= 0) return "C";
            if (score.compareTo(new BigDecimal("60")) >= 0) return "D";
            return "F";
        }
        return null;
    }

    private void saveGradeHistory(Grade grade, Long modifiedBy) {
        GradeHistory history = new GradeHistory();
        history.setGradeId(grade.getId());
        history.setOldScore(grade.getScore());
        history.setOldComment(grade.getComment());
        history.setModifiedBy(modifiedBy);
        gradeHistoryRepository.save(history);
    }

    private BigDecimal calculateAverage(List<BigDecimal> scores) {
        if (scores.isEmpty()) return BigDecimal.ZERO;
        BigDecimal sum = scores.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
        return sum.divide(new BigDecimal(scores.size()), 2, RoundingMode.HALF_UP);
    }

    private List<ScoreDistributionDTO> calculateScoreDistribution(List<BigDecimal> scores) {
        List<ScoreDistributionDTO> distribution = new ArrayList<>();
        int[] ranges = new int[6];
        for (BigDecimal score : scores) {
            if (score.compareTo(new BigDecimal("90")) >= 0) ranges[0]++;
            else if (score.compareTo(new BigDecimal("80")) >= 0) ranges[1]++;
            else if (score.compareTo(new BigDecimal("70")) >= 0) ranges[2]++;
            else if (score.compareTo(new BigDecimal("60")) >= 0) ranges[3]++;
            else ranges[4]++;
        }
        distribution.add(new ScoreDistributionDTO("90-100", ranges[0]));
        distribution.add(new ScoreDistributionDTO("80-89", ranges[1]));
        distribution.add(new ScoreDistributionDTO("70-79", ranges[2]));
        distribution.add(new ScoreDistributionDTO("60-69", ranges[3]));
        distribution.add(new ScoreDistributionDTO("<60", ranges[4]));
        return distribution;
    }

    private Map<String, Integer> calculateGradeLevelDistribution(List<Grade> grades) {
        Map<String, Integer> distribution = new HashMap<>();
        distribution.put("A", 0);
        distribution.put("B", 0);
        distribution.put("C", 0);
        distribution.put("D", 0);
        distribution.put("F", 0);
        for (Grade grade : grades) {
            if (grade.getGradeLevel() != null) {
                distribution.merge(grade.getGradeLevel(), 1, Integer::sum);
            }
        }
        return distribution;
    }

    private List<DimensionStatisticsDTO> calculateDimensionStatistics(Long assignmentId, List<GradeDimension> dimensions) {
        List<DimensionStatisticsDTO> result = new ArrayList<>();
        for (GradeDimension dimension : dimensions) {
            List<Grade> dimensionGrades = gradeRepository.findAll().stream()
                    .filter(g -> g.getDimensionId() != null && g.getDimensionId().equals(dimension.getId()))
                    .collect(Collectors.toList());

            if (dimensionGrades.isEmpty()) continue;

            List<BigDecimal> scores = dimensionGrades.stream().map(Grade::getScore).collect(Collectors.toList());
            result.add(new DimensionStatisticsDTO(
                    dimension.getId(),
                    dimension.getName(),
                    calculateAverage(scores),
                    scores.stream().max(BigDecimal::compareTo).orElse(BigDecimal.ZERO),
                    scores.stream().min(BigDecimal::compareTo).orElse(BigDecimal.ZERO)
            ));
        }
        return result;
    }

    private int getTotalStudentsCount() {
        return (int) userRepository.findAll().stream()
                .filter(u -> "ROLE_STUDENT".equals(u.getRole()))
                .count();
    }

    private GradeDimensionDTO convertToDimensionDTO(GradeDimension dimension) {
        return new GradeDimensionDTO(
                dimension.getId(),
                dimension.getAssignmentId(),
                dimension.getName(),
                dimension.getDescription(),
                dimension.getWeight(),
                dimension.getMaxScore()
        );
    }

    private CommentTemplateDTO convertToTemplateDTO(CommentTemplate template) {
        return new CommentTemplateDTO(
                template.getId(),
                template.getAssignmentId(),
                template.getDimensionId(),
                template.getTitle(),
                template.getContent(),
                template.getScoreMin(),
                template.getScoreMax()
        );
    }
}
