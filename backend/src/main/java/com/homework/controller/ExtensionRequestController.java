package com.homework.controller;

import com.homework.dto.ApiResponse;
import com.homework.dto.BatchApproveDTO;
import com.homework.dto.CreateNotificationRequest;
import com.homework.dto.ExtensionRequestApproveDTO;
import com.homework.dto.ExtensionRequestCreateDTO;
import com.homework.dto.ExtensionRequestDetailDTO;
import com.homework.entity.Assignment;
import com.homework.entity.ExtensionRequest;
import com.homework.entity.User;
import com.homework.repository.AssignmentRepository;
import com.homework.repository.UserRepository;
import com.homework.service.ExtensionRequestService;
import com.homework.service.NotificationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Slf4j
@RestController
@RequestMapping("/api/extension")
@Tag(name = "延期申请管理", description = "作业延期申请相关接口")
public class ExtensionRequestController {

    @Autowired
    private ExtensionRequestService extensionRequestService;

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private AssignmentRepository assignmentRepository;

    @Autowired
    private com.homework.repository.ExtensionRequestRepository extensionRequestRepository;

    @PostMapping("/request")
    @Operation(summary = "提交延期申请")
    public ApiResponse<ExtensionRequest> createRequest(
            Authentication authentication,
            @Valid @RequestBody ExtensionRequestCreateDTO dto) {
        String username = authentication.getName();
        ExtensionRequest request = extensionRequestService.createRequest(username, dto);
        return ApiResponse.success("申请提交成功", request);
    }

    @PostMapping("/approve/{id}")
    @Operation(summary = "审批延期申请")
    public ApiResponse<ExtensionRequest> approveRequest(
            Authentication authentication,
            @PathVariable Long id,
            @Valid @RequestBody ExtensionRequestApproveDTO dto) {
        String username = authentication.getName();
        ExtensionRequest request = extensionRequestService.approveRequest(username, id, dto);
        sendExtensionResultNotification(request);
        return ApiResponse.success("审批成功", request);
    }

    @PostMapping("/batch-approve")
    @Operation(summary = "批量审批延期申请")
    public ApiResponse<Void> batchApprove(
            Authentication authentication,
            @Valid @RequestBody BatchApproveDTO dto) {
        String username = authentication.getName();
        ExtensionRequestApproveDTO approveDTO = new ExtensionRequestApproveDTO();
        approveDTO.setApproved(dto.getApproved());
        approveDTO.setApprovedDeadline(dto.getApprovedDeadline());
        approveDTO.setApproveComment(dto.getApproveComment());
        extensionRequestService.batchApprove(username, dto.getRequestIds(), approveDTO);
        for (Long requestId : dto.getRequestIds()) {
            Optional<ExtensionRequest> requestOpt = extensionRequestRepository.findById(requestId);
            requestOpt.ifPresent(this::sendExtensionResultNotification);
        }
        return ApiResponse.success("批量审批成功", null);
    }

    private void sendExtensionResultNotification(ExtensionRequest request) {
        Optional<User> studentOpt = userRepository.findById(request.getStudentId());
        Optional<Assignment> assignmentOpt = assignmentRepository.findById(request.getAssignmentId());

        if (studentOpt.isPresent() && assignmentOpt.isPresent()) {
            User student = studentOpt.get();
            Assignment assignment = assignmentOpt.get();

            String status = request.getStatus() == ExtensionRequest.RequestStatus.APPROVED ? "已批准" : "已拒绝";
            String title = "延期申请" + status + "：" + assignment.getTitle();
            String content = "您的作业「" + assignment.getTitle() + "」延期申请" + status + "。";
            if (request.getApproveComment() != null) {
                content += " 审批意见：" + request.getApproveComment();
            }

            CreateNotificationRequest notificationRequest = new CreateNotificationRequest();
            notificationRequest.setUserId(student.getId());
            notificationRequest.setType("EXTENSION_RESULT");
            notificationRequest.setTitle(title);
            notificationRequest.setContent(content);
            notificationRequest.setRelatedId(assignment.getId());
            notificationRequest.setRelatedType("ASSIGNMENT");
            notificationService.createNotification(notificationRequest);
        }
    }

    @GetMapping("/my-requests")
    @Operation(summary = "获取我的延期申请列表")
    public ApiResponse<List<ExtensionRequestDetailDTO>> getMyRequests(Authentication authentication) {
        String username = authentication.getName();
        List<ExtensionRequestDetailDTO> requests = extensionRequestService.getMyRequests(username);
        return ApiResponse.success(requests);
    }

    @GetMapping("/all")
    @Operation(summary = "获取所有延期申请列表")
    public ApiResponse<List<ExtensionRequestDetailDTO>> getAllRequests() {
        List<ExtensionRequestDetailDTO> requests = extensionRequestService.getAllRequests();
        return ApiResponse.success(requests);
    }

    @GetMapping("/status/{status}")
    @Operation(summary = "按状态获取延期申请列表")
    public ApiResponse<List<ExtensionRequestDetailDTO>> getRequestsByStatus(@PathVariable String status) {
        ExtensionRequest.RequestStatus requestStatus = ExtensionRequest.RequestStatus.valueOf(status.toUpperCase());
        List<ExtensionRequestDetailDTO> requests = extensionRequestService.getRequestsByStatus(requestStatus);
        return ApiResponse.success(requests);
    }

    @GetMapping("/assignment/{assignmentId}")
    @Operation(summary = "获取指定作业的延期申请列表")
    public ApiResponse<List<ExtensionRequestDetailDTO>> getRequestsByAssignment(@PathVariable Long assignmentId) {
        List<ExtensionRequestDetailDTO> requests = extensionRequestService.getRequestsByAssignment(assignmentId);
        return ApiResponse.success(requests);
    }

    @GetMapping("/deadline/{studentId}/{assignmentId}")
    @Operation(summary = "获取学生的作业截止时间")
    public ApiResponse<LocalDateTime> getStudentDeadline(
            @PathVariable Long studentId,
            @PathVariable Long assignmentId) {
        LocalDateTime deadline = extensionRequestService.getStudentDeadline(studentId, assignmentId);
        return ApiResponse.success(deadline);
    }
}
