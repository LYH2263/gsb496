package com.homework.service;

import com.homework.dto.AnnotationDTO;
import com.homework.dto.PreviewHistoryDTO;
import com.homework.dto.PreviewResponse;
import com.homework.dto.SubmissionInfo;
import com.homework.entity.Annotation;
import com.homework.entity.PreviewHistory;
import com.homework.entity.Submission;
import com.homework.entity.User;
import com.homework.exception.BusinessException;
import com.homework.exception.ResourceNotFoundException;
import com.homework.repository.AnnotationRepository;
import com.homework.repository.PreviewHistoryRepository;
import com.homework.repository.SubmissionRepository;
import com.homework.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
public class PreviewService {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Autowired
    private SubmissionRepository submissionRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PreviewHistoryRepository previewHistoryRepository;

    @Autowired
    private AnnotationRepository annotationRepository;

    @Autowired
    private FileConvertService fileConvertService;

    @Value("${file.upload.path}")
    private String uploadPath;

    public PreviewResponse getPreviewInfo(Long submissionId, String username) {
        log.info("Getting preview info for submission {} by user {}", submissionId, username);

        Submission submission = submissionRepository.findById(submissionId)
                .orElseThrow(() -> new ResourceNotFoundException("提交记录不存在"));

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("用户不存在"));

        PreviewResponse response = new PreviewResponse();
        response.setSubmissionId(submissionId);
        response.setFileName(submission.getFileOriginalName());
        response.setFileType(submission.getFileExt());
        response.setFileSize(submission.getFileSize());

        boolean needConvert = fileConvertService.needConvert(submission.getFileExt());
        response.setNeedConvert(needConvert);

        if (needConvert) {
            if (submission.getConvertedPdfName() != null &&
                    fileConvertService.checkConvertedFileExists(submission.getConvertedPdfName())) {
                response.setConvertedUrl("/api/preview/downloadConverted/" + submission.getConvertedPdfName());
                response.setConvertStatus("COMPLETED");
            } else {
                response.setConvertStatus(submission.getConvertStatus() != null ?
                        submission.getConvertStatus() : "NOT_STARTED");
            }
        }

        response.setPreviewUrl("/api/preview/download/" + submissionId);

        return response;
    }

    @Transactional
    public PreviewResponse startConversion(Long submissionId, String username) throws Exception {
        log.info("Starting conversion for submission {} by user {}", submissionId, username);

        Submission submission = submissionRepository.findById(submissionId)
                .orElseThrow(() -> new ResourceNotFoundException("提交记录不存在"));

        if (!fileConvertService.needConvert(submission.getFileExt())) {
            throw new BusinessException("该文件类型不需要转换");
        }

        submission.setConvertStatus("PROCESSING");
        submissionRepository.save(submission);

        String convertedFileName = fileConvertService.convertToPdf(
                submission.getFileStorageName(),
                submission.getFileOriginalName()
        );

        submission.setConvertedPdfName(convertedFileName);
        submission.setConvertStatus("COMPLETED");
        submissionRepository.save(submission);

        return getPreviewInfo(submissionId, username);
    }

    public Submission getSubmissionById(Long submissionId) {
        return submissionRepository.findById(submissionId)
                .orElseThrow(() -> new ResourceNotFoundException("提交记录不存在"));
    }

    @Transactional
    public void recordPreviewStart(Long submissionId, String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("用户不存在"));

        Submission submission = submissionRepository.findById(submissionId)
                .orElseThrow(() -> new ResourceNotFoundException("提交记录不存在"));

        PreviewHistory history = new PreviewHistory();
        history.setUserId(user.getId());
        history.setSubmissionId(submissionId);
        history.setFileName(submission.getFileOriginalName());
        previewHistoryRepository.save(history);
    }

    @Transactional
    public void updatePreviewEnd(Long submissionId, String username, Integer durationSeconds,
                                  Integer pageCount, Integer lastPage) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("用户不存在"));

        List<PreviewHistory> histories = previewHistoryRepository
                .findByUserIdOrderByPreviewTimeDesc(user.getId());

        if (!histories.isEmpty()) {
            PreviewHistory history = histories.stream()
                    .filter(h -> h.getSubmissionId().equals(submissionId))
                    .findFirst()
                    .orElse(null);

            if (history != null) {
                history.setDurationSeconds(durationSeconds);
                history.setPageCount(pageCount);
                history.setLastPage(lastPage);
                previewHistoryRepository.save(history);
            }
        }
    }

    public List<PreviewHistoryDTO> getPreviewHistory(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("用户不存在"));

        return previewHistoryRepository.findByUserIdOrderByPreviewTimeDesc(user.getId())
                .stream()
                .map(this::convertToHistoryDTO)
                .collect(Collectors.toList());
    }

    public List<PreviewHistoryDTO> getRecentPreviewHistory(String username, int limit) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("用户不存在"));

        return previewHistoryRepository.findRecentByUserId(user.getId(), PageRequest.of(0, limit))
                .stream()
                .map(this::convertToHistoryDTO)
                .collect(Collectors.toList());
    }

    public List<SubmissionInfo> getRecentlyViewedSubmissions(String username, int limit) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("用户不存在"));

        List<Long> submissionIds = previewHistoryRepository
                .findRecentlyViewedSubmissionIds(user.getId(), PageRequest.of(0, limit));

        return submissionIds.stream()
                .map(id -> submissionRepository.findById(id).orElse(null))
                .filter(s -> s != null)
                .map(s -> new SubmissionInfo(
                        s.getId(),
                        s.getSubmitCount(),
                        s.getFileOriginalName(),
                        s.getFileSize(),
                        s.getFileExt(),
                        s.getSubmitTime().format(DATE_FORMATTER),
                        s.getStudentId(),
                        s.getConvertedPdfName(),
                        s.getConvertStatus()
                ))
                .collect(Collectors.toList());
    }

    @Transactional
    public AnnotationDTO saveAnnotation(AnnotationDTO dto, String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("用户不存在"));

        if (!"ROLE_ADMIN".equals(user.getRole()) && !"ROLE_TEACHER".equals(user.getRole())) {
            throw new BusinessException("只有管理员和教师可以添加批注");
        }

        Annotation annotation = new Annotation();
        annotation.setSubmissionId(dto.getSubmissionId());
        annotation.setUserId(user.getId());
        annotation.setPageNumber(dto.getPageNumber());
        annotation.setAnnotationType(dto.getAnnotationType());
        annotation.setColor(dto.getColor());
        annotation.setStrokeWidth(dto.getStrokeWidth());
        annotation.setOpacity(dto.getOpacity());
        annotation.setPoints(dto.getPoints());
        annotation.setTextContent(dto.getTextContent());
        annotation.setXPosition(dto.getXPosition());
        annotation.setYPosition(dto.getYPosition());
        annotation.setWidth(dto.getWidth());
        annotation.setHeight(dto.getHeight());

        annotation = annotationRepository.save(annotation);
        return convertToAnnotationDTO(annotation, user.getName());
    }

    @Transactional
    public AnnotationDTO updateAnnotation(Long annotationId, AnnotationDTO dto, String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("用户不存在"));

        Annotation annotation = annotationRepository.findById(annotationId)
                .orElseThrow(() -> new ResourceNotFoundException("批注不存在"));

        if (!annotation.getUserId().equals(user.getId())) {
            throw new BusinessException("只能修改自己创建的批注");
        }

        annotation.setPageNumber(dto.getPageNumber());
        annotation.setAnnotationType(dto.getAnnotationType());
        annotation.setColor(dto.getColor());
        annotation.setStrokeWidth(dto.getStrokeWidth());
        annotation.setOpacity(dto.getOpacity());
        annotation.setPoints(dto.getPoints());
        annotation.setTextContent(dto.getTextContent());
        annotation.setXPosition(dto.getXPosition());
        annotation.setYPosition(dto.getYPosition());
        annotation.setWidth(dto.getWidth());
        annotation.setHeight(dto.getHeight());

        annotation = annotationRepository.save(annotation);
        return convertToAnnotationDTO(annotation, user.getName());
    }

    @Transactional
    public void deleteAnnotation(Long annotationId, String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("用户不存在"));

        Annotation annotation = annotationRepository.findById(annotationId)
                .orElseThrow(() -> new ResourceNotFoundException("批注不存在"));

        if (!annotation.getUserId().equals(user.getId()) &&
                !"ROLE_ADMIN".equals(user.getRole())) {
            throw new BusinessException("无权限删除此批注");
        }

        annotationRepository.delete(annotation);
    }

    public List<AnnotationDTO> getAnnotationsBySubmission(Long submissionId) {
        return annotationRepository.findBySubmissionIdOrderByPageNumberAscCreateTimeAsc(submissionId)
                .stream()
                .map(annotation -> {
                    String userName = userRepository.findById(annotation.getUserId())
                            .map(User::getName)
                            .orElse("未知用户");
                    return convertToAnnotationDTO(annotation, userName);
                })
                .collect(Collectors.toList());
    }

    public List<AnnotationDTO> getAnnotationsBySubmissionAndPage(Long submissionId, Integer pageNumber) {
        return annotationRepository.findBySubmissionIdAndPageNumberOrderByCreateTimeAsc(submissionId, pageNumber)
                .stream()
                .map(annotation -> {
                    String userName = userRepository.findById(annotation.getUserId())
                            .map(User::getName)
                            .orElse("未知用户");
                    return convertToAnnotationDTO(annotation, userName);
                })
                .collect(Collectors.toList());
    }

    private PreviewHistoryDTO convertToHistoryDTO(PreviewHistory history) {
        String userName = userRepository.findById(history.getUserId())
                .map(User::getName)
                .orElse("未知用户");

        return new PreviewHistoryDTO(
                history.getId(),
                history.getSubmissionId(),
                history.getUserId(),
                userName,
                history.getFileName(),
                history.getPreviewTime().format(DATE_FORMATTER),
                history.getDurationSeconds(),
                history.getPageCount(),
                history.getLastPage()
        );
    }

    private AnnotationDTO convertToAnnotationDTO(Annotation annotation, String userName) {
        return new AnnotationDTO(
                annotation.getId(),
                annotation.getSubmissionId(),
                annotation.getUserId(),
                userName,
                annotation.getPageNumber(),
                annotation.getAnnotationType(),
                annotation.getColor(),
                annotation.getStrokeWidth(),
                annotation.getOpacity(),
                annotation.getPoints(),
                annotation.getTextContent(),
                annotation.getXPosition(),
                annotation.getYPosition(),
                annotation.getWidth(),
                annotation.getHeight(),
                annotation.getCreateTime().format(DATE_FORMATTER),
                annotation.getUpdateTime().format(DATE_FORMATTER)
        );
    }
}
