package com.homework.service;

import com.homework.dto.SubmissionInfo;
import com.homework.entity.Assignment;
import com.homework.entity.Submission;
import com.homework.entity.User;
import com.homework.exception.*;
import com.homework.repository.AssignmentRepository;
import com.homework.repository.SubmissionRepository;
import com.homework.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
public class SubmissionService {

    private static final Long DEFAULT_ASSIGNMENT_ID = 1L;
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Autowired
    private SubmissionRepository submissionRepository;

    @Autowired
    private AssignmentRepository assignmentRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ExtensionRequestService extensionRequestService;

    @Value("${file.upload.path}")
    private String uploadPath;

    @Transactional
    public synchronized void uploadSubmission(String username, MultipartFile file) {
        log.info("User {} attempting to upload file: {}", username, file.getOriginalFilename());
        uploadSubmissionForAssignment(username, DEFAULT_ASSIGNMENT_ID, file);
    }

    @Transactional
    public synchronized void uploadSubmissionForAssignment(String username, Long assignmentId, MultipartFile file) {
        log.info("User {} attempting to upload file: {} for assignment {}", username, file.getOriginalFilename(), assignmentId);

        User user = findUserByUsername(username);
        validateStudentRole(user);

        Assignment assignment = findAssignmentById(assignmentId);

        // Check if submission is allowed (deadline check)
        if (!extensionRequestService.canSubmit(user.getId(), assignmentId)) {
            LocalDateTime deadline = extensionRequestService.getStudentDeadline(user.getId(), assignmentId);
            log.warn("User {} attempted to submit after deadline: {}", username, deadline);
            throw new FileUploadException("已超过作业提交截止时间");
        }

        // Check submission count with synchronization to prevent race condition
        Integer submitCount = submissionRepository.countByStudentIdAndAssignmentId(user.getId(), assignmentId);
        if (submitCount >= assignment.getMaxSubmitTimes()) {
            log.warn("User {} exceeded submission limit: {}/{}", username, submitCount, assignment.getMaxSubmitTimes());
            throw new FileUploadException("已达到最大提交次数限制");
        }

        // Validate file
        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || originalFilename.isEmpty()) {
            throw new FileUploadException("文件名不能为空");
        }

        String fileExt = getFileExtension(originalFilename);
        validateFileType(fileExt, assignment.getAllowedTypes());
        validateFileSize(file.getSize(), assignment.getMaxFileSizeMb());

        // Save file
        Path filePath = null;
        try {
            String storageFileName = UUID.randomUUID().toString() + "." + fileExt;
            validateFileName(storageFileName); // Security check

            Path uploadDir = Paths.get(uploadPath);
            if (!Files.exists(uploadDir)) {
                Files.createDirectories(uploadDir);
            }

            filePath = uploadDir.resolve(storageFileName);
            file.transferTo(filePath.toFile());
            log.info("File saved successfully: {}", storageFileName);

            // Save submission record
            Submission submission = new Submission();
            submission.setAssignmentId(assignmentId);
            submission.setStudentId(user.getId());
            submission.setSubmitCount(submitCount + 1);
            submission.setFileOriginalName(originalFilename);
            submission.setFileStorageName(storageFileName);
            submission.setFileSize(file.getSize());
            submission.setFileExt(fileExt);

            submissionRepository.save(submission);
            log.info("User {} successfully submitted file, count: {}/{}", username, submitCount + 1, assignment.getMaxSubmitTimes());

        } catch (Exception e) {
            // Rollback: delete uploaded file if any error occurs after saving the file
            if (filePath != null) {
                try {
                    Files.deleteIfExists(filePath);
                    log.info("Rolled back file upload due to error");
                } catch (IOException ex) {
                    log.error("Failed to delete file during rollback: {}", filePath, ex);
                }
            }
            log.error("File upload failed for user {}: {}", username, e.getMessage(), e);
            if (e instanceof BusinessException businessException) {
                throw businessException;
            }
            throw new FileUploadException("文件上传失败，请稍后重试", e);
        }
    }

    public SubmissionInfo getMyLatestSubmission(String username) {
        log.debug("Fetching latest submission for user: {}", username);
        User user = findUserByUsername(username);

        return submissionRepository.findLatestByStudentIdAndAssignmentId(user.getId(), DEFAULT_ASSIGNMENT_ID)
                .map(this::convertToSubmissionInfo)
                .orElse(null);
    }

    public SubmissionInfo getMyLatestSubmissionForAssignment(String username, Long assignmentId) {
        log.debug("Fetching latest submission for user: {} and assignment: {}", username, assignmentId);
        User user = findUserByUsername(username);

        return submissionRepository.findLatestByStudentIdAndAssignmentId(user.getId(), assignmentId)
                .map(this::convertToSubmissionInfo)
                .orElse(null);
    }

    public List<SubmissionInfo> getMyHistory(String username) {
        log.debug("Fetching submission history for user: {}", username);
        User user = findUserByUsername(username);

        return submissionRepository.findByStudentIdAndAssignmentIdOrderBySubmitTimeDesc(user.getId(), DEFAULT_ASSIGNMENT_ID)
                .stream()
                .map(this::convertToSubmissionInfo)
                .collect(Collectors.toList());
    }

    public List<SubmissionInfo> getMyHistoryForAssignment(String username, Long assignmentId) {
        log.debug("Fetching submission history for user: {} and assignment: {}", username, assignmentId);
        User user = findUserByUsername(username);

        return submissionRepository.findByStudentIdAndAssignmentIdOrderBySubmitTimeDesc(user.getId(), assignmentId)
                .stream()
                .map(this::convertToSubmissionInfo)
                .collect(Collectors.toList());
    }

    public Integer getMySubmitCount(String username) {
        User user = findUserByUsername(username);
        return submissionRepository.countByStudentIdAndAssignmentId(user.getId(), DEFAULT_ASSIGNMENT_ID);
    }

    public Integer getMySubmitCountForAssignment(String username, Long assignmentId) {
        User user = findUserByUsername(username);
        return submissionRepository.countByStudentIdAndAssignmentId(user.getId(), assignmentId);
    }

    public File getLatestSubmissionFile(String username) {
        log.debug("Fetching latest submission file for user: {}", username);
        User user = findUserByUsername(username);

        Submission submission = submissionRepository.findLatestByStudentIdAndAssignmentId(user.getId(), DEFAULT_ASSIGNMENT_ID)
                .orElseThrow(() -> new ResourceNotFoundException("未找到提交记录"));

        return getSubmissionFile(submission);
    }

    // Helper methods

    private User findUserByUsername(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new UserNotFoundException("用户不存在"));
    }

    private Assignment findAssignmentById(Long assignmentId) {
        return assignmentRepository.findById(assignmentId)
                .orElseThrow(() -> new ResourceNotFoundException("作业不存在"));
    }

    private void validateStudentRole(User user) {
        if (!"ROLE_STUDENT".equals(user.getRole())) {
            throw new PermissionDeniedException("只有学生可以提交作业");
        }
    }

    private void validateFileType(String fileExt, String allowedTypes) {
        List<String> allowedTypeList = Arrays.asList(allowedTypes.split(","));
        if (!allowedTypeList.contains(fileExt.toLowerCase())) {
            log.warn("Invalid file type: {}, allowed: {}", fileExt, allowedTypes);
            throw new FileUploadException("不支持的文件类型，仅允许：" + allowedTypes);
        }
    }

    private void validateFileSize(long fileSize, Integer maxFileSizeMb) {
        long maxSizeBytes = (long) maxFileSizeMb * 1024 * 1024;
        if (fileSize > maxSizeBytes) {
            log.warn("File size {} exceeds limit {}", fileSize, maxSizeBytes);
            throw new FileUploadException("文件大小超过限制，最大允许：" + maxFileSizeMb + "MB");
        }
    }

    private void validateFileName(String fileName) {
        if (fileName.contains("..") || fileName.contains("/") || fileName.contains("\\")) {
            log.error("Security: Path traversal attempt detected in filename: {}", fileName);
            throw new FileUploadException("非法的文件名");
        }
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

    private String getFileExtension(String filename) {
        int lastDotIndex = filename.lastIndexOf('.');
        if (lastDotIndex > 0 && lastDotIndex < filename.length() - 1) {
            return filename.substring(lastDotIndex + 1);
        }
        return "";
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
}
