package com.homework.controller;

import com.homework.dto.ApiResponse;
import com.homework.dto.AssignmentUpdateRequest;
import com.homework.dto.CreateNotificationRequest;
import com.homework.entity.Assignment;
import com.homework.entity.User;
import com.homework.repository.UserRepository;
import com.homework.service.AssignmentService;
import com.homework.service.NotificationService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/assignment")
public class AssignmentController {

    @Autowired
    private AssignmentService assignmentService;

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private UserRepository userRepository;

    @GetMapping("/current")
    public ApiResponse<Assignment> getCurrentAssignment() {
        Assignment assignment = assignmentService.getCurrentAssignment();
        return ApiResponse.success(assignment);
    }

    @GetMapping("/all")
    public ApiResponse<java.util.List<Assignment>> getAllAssignments() {
        java.util.List<Assignment> assignments = assignmentService.getAllAssignments();
        return ApiResponse.success(assignments);
    }

    @PostMapping("/update")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ApiResponse<Assignment> updateAssignment(@Valid @RequestBody AssignmentUpdateRequest request) {
        Assignment assignment = assignmentService.updateAssignment(request);
        return ApiResponse.success("作业更新成功", assignment);
    }

    @PostMapping("/create")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ApiResponse<Assignment> createAssignment(@Valid @RequestBody AssignmentUpdateRequest request) {
        Assignment assignment = assignmentService.createAssignment(request);
        sendAssignmentPublishNotification(assignment);
        return ApiResponse.success("作业创建成功", assignment);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ApiResponse<Assignment> updateAssignmentById(@PathVariable Long id, @Valid @RequestBody AssignmentUpdateRequest request) {
        Assignment assignment = assignmentService.updateAssignmentById(id, request);
        return ApiResponse.success("作业更新成功", assignment);
    }

    private void sendAssignmentPublishNotification(Assignment assignment) {
        List<User> students = userRepository.findByRole("ROLE_STUDENT");
        String title = "新作业发布：" + assignment.getTitle();
        String content = "作业「" + assignment.getTitle() + "」已发布，请及时查看并完成提交。";

        for (User student : students) {
            CreateNotificationRequest request = new CreateNotificationRequest();
            request.setUserId(student.getId());
            request.setType("ASSIGNMENT_PUBLISH");
            request.setTitle(title);
            request.setContent(content);
            request.setRelatedId(assignment.getId());
            request.setRelatedType("ASSIGNMENT");
            notificationService.createNotification(request);
        }
    }
}
