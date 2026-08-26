package com.homework.service;

import com.homework.dto.ExtensionRequestApproveDTO;
import com.homework.dto.ExtensionRequestCreateDTO;
import com.homework.dto.ExtensionRequestDetailDTO;
import com.homework.entity.Assignment;
import com.homework.entity.ExtensionRequest;
import com.homework.entity.User;
import com.homework.exception.PermissionDeniedException;
import com.homework.exception.ResourceNotFoundException;
import com.homework.repository.AssignmentRepository;
import com.homework.repository.ExtensionRequestRepository;
import com.homework.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
public class ExtensionRequestService {

    @Autowired
    private ExtensionRequestRepository extensionRequestRepository;

    @Autowired
    private AssignmentRepository assignmentRepository;

    @Autowired
    private UserRepository userRepository;

    @Transactional
    public ExtensionRequest createRequest(String username, ExtensionRequestCreateDTO dto) {
        log.info("User {} creating extension request for assignment {}", username, dto.getAssignmentId());

        User student = findUserByUsername(username);
        validateStudentRole(student);

        Assignment assignment = assignmentRepository.findById(dto.getAssignmentId())
                .orElseThrow(() -> new ResourceNotFoundException("作业不存在"));

        if (dto.getRequestedDeadline().isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("延期截止时间不能早于当前时间");
        }

        if (assignment.getDeadline() != null && dto.getRequestedDeadline().isBefore(assignment.getDeadline())) {
            throw new IllegalArgumentException("延期截止时间不能早于原截止时间");
        }

        ExtensionRequest request = new ExtensionRequest();
        request.setAssignmentId(dto.getAssignmentId());
        request.setStudentId(student.getId());
        request.setReason(dto.getReason());
        request.setRequestedDeadline(dto.getRequestedDeadline());
        request.setStatus(ExtensionRequest.RequestStatus.PENDING);

        return extensionRequestRepository.save(request);
    }

    @Transactional
    public ExtensionRequest approveRequest(String username, Long requestId, ExtensionRequestApproveDTO dto) {
        log.info("Admin {} approving extension request {}", username, requestId);

        User approver = findUserByUsername(username);
        validateAdminRole(approver);

        ExtensionRequest request = extensionRequestRepository.findById(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("延期申请不存在"));

        if (request.getStatus() != ExtensionRequest.RequestStatus.PENDING) {
            throw new IllegalStateException("该申请已被处理，无法重复审批");
        }

        if (dto.getApproved()) {
            request.setStatus(ExtensionRequest.RequestStatus.APPROVED);
            if (dto.getApprovedDeadline() != null) {
                request.setApprovedDeadline(dto.getApprovedDeadline());
            } else {
                request.setApprovedDeadline(request.getRequestedDeadline());
            }
        } else {
            request.setStatus(ExtensionRequest.RequestStatus.REJECTED);
        }

        request.setApproverId(approver.getId());
        request.setApproveComment(dto.getApproveComment());
        request.setApproveTime(LocalDateTime.now());

        return extensionRequestRepository.save(request);
    }

    @Transactional
    public void batchApprove(String username, List<Long> requestIds, ExtensionRequestApproveDTO dto) {
        log.info("Admin {} batch approving {} extension requests", username, requestIds.size());

        User approver = findUserByUsername(username);
        validateAdminRole(approver);

        for (Long requestId : requestIds) {
            try {
                ExtensionRequest request = extensionRequestRepository.findById(requestId)
                        .orElse(null);
                if (request != null && request.getStatus() == ExtensionRequest.RequestStatus.PENDING) {
                    if (dto.getApproved()) {
                        request.setStatus(ExtensionRequest.RequestStatus.APPROVED);
                        if (dto.getApprovedDeadline() != null) {
                            request.setApprovedDeadline(dto.getApprovedDeadline());
                        } else {
                            request.setApprovedDeadline(request.getRequestedDeadline());
                        }
                    } else {
                        request.setStatus(ExtensionRequest.RequestStatus.REJECTED);
                    }
                    request.setApproverId(approver.getId());
                    request.setApproveComment(dto.getApproveComment());
                    request.setApproveTime(LocalDateTime.now());
                    extensionRequestRepository.save(request);
                }
            } catch (Exception e) {
                log.error("Failed to approve request {}: {}", requestId, e.getMessage());
            }
        }
    }

    public List<ExtensionRequestDetailDTO> getMyRequests(String username) {
        User student = findUserByUsername(username);
        List<ExtensionRequest> requests = extensionRequestRepository.findByStudentId(student.getId());
        return requests.stream()
                .map(this::convertToDetailDTO)
                .collect(Collectors.toList());
    }

    public List<ExtensionRequestDetailDTO> getRequestsByAssignment(Long assignmentId) {
        List<ExtensionRequest> requests = extensionRequestRepository.findByAssignmentId(assignmentId);
        return requests.stream()
                .map(this::convertToDetailDTO)
                .collect(Collectors.toList());
    }

    public List<ExtensionRequestDetailDTO> getRequestsByStatus(ExtensionRequest.RequestStatus status) {
        List<ExtensionRequest> requests = extensionRequestRepository.findByStatus(status);
        return requests.stream()
                .map(this::convertToDetailDTO)
                .collect(Collectors.toList());
    }

    public List<ExtensionRequestDetailDTO> getAllRequests() {
        List<ExtensionRequest> requests = extensionRequestRepository.findAll();
        return requests.stream()
                .map(this::convertToDetailDTO)
                .collect(Collectors.toList());
    }

    public LocalDateTime getStudentDeadline(Long studentId, Long assignmentId) {
        Assignment assignment = assignmentRepository.findById(assignmentId)
                .orElseThrow(() -> new ResourceNotFoundException("作业不存在"));

        List<ExtensionRequest> approvedRequests = extensionRequestRepository
                .findByAssignmentIdAndStudentId(assignmentId, studentId)
                .stream()
                .filter(r -> r.getStatus() == ExtensionRequest.RequestStatus.APPROVED)
                .sorted((r1, r2) -> r2.getApproveTime().compareTo(r1.getApproveTime()))
                .collect(Collectors.toList());

        if (!approvedRequests.isEmpty() && approvedRequests.get(0).getApprovedDeadline() != null) {
            return approvedRequests.get(0).getApprovedDeadline();
        }

        return assignment.getDeadline();
    }

    public boolean canSubmit(Long studentId, Long assignmentId) {
        LocalDateTime deadline = getStudentDeadline(studentId, assignmentId);
        if (deadline == null) {
            return true;
        }
        return LocalDateTime.now().isBefore(deadline);
    }

    private ExtensionRequestDetailDTO convertToDetailDTO(ExtensionRequest request) {
        ExtensionRequestDetailDTO dto = new ExtensionRequestDetailDTO();
        dto.setId(request.getId());
        dto.setAssignmentId(request.getAssignmentId());
        dto.setStudentId(request.getStudentId());
        dto.setReason(request.getReason());
        dto.setRequestedDeadline(request.getRequestedDeadline());
        dto.setStatus(request.getStatus().name());
        dto.setApprovedDeadline(request.getApprovedDeadline());
        dto.setApproverId(request.getApproverId());
        dto.setApproveComment(request.getApproveComment());
        dto.setRequestTime(request.getRequestTime());
        dto.setApproveTime(request.getApproveTime());

        assignmentRepository.findById(request.getAssignmentId()).ifPresent(assignment -> {
            dto.setAssignmentTitle(assignment.getTitle());
            dto.setOriginalDeadline(assignment.getDeadline());
        });

        userRepository.findById(request.getStudentId()).ifPresent(student -> {
            dto.setStudentUsername(student.getUsername());
            dto.setStudentName(student.getName());
        });

        if (request.getApproverId() != null) {
            userRepository.findById(request.getApproverId()).ifPresent(approver -> {
                dto.setApproverName(approver.getName());
            });
        }

        return dto;
    }

    private User findUserByUsername(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("用户不存在"));
    }

    private void validateStudentRole(User user) {
        if (!"ROLE_STUDENT".equals(user.getRole())) {
            throw new PermissionDeniedException("只有学生可以申请延期");
        }
    }

    private void validateAdminRole(User user) {
        if (!"ROLE_ADMIN".equals(user.getRole())) {
            throw new PermissionDeniedException("只有管理员可以审批延期申请");
        }
    }
}
