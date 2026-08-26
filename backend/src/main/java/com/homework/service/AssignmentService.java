package com.homework.service;

import com.homework.dto.AssignmentUpdateRequest;
import com.homework.entity.Assignment;
import com.homework.exception.ResourceNotFoundException;
import com.homework.repository.AssignmentRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class AssignmentService {

    private static final Long DEFAULT_ASSIGNMENT_ID = 1L;

    @Autowired
    private AssignmentRepository assignmentRepository;

    public Assignment getCurrentAssignment() {
        log.debug("Fetching current assignment");
        return assignmentRepository.findById(DEFAULT_ASSIGNMENT_ID)
                .orElseThrow(() -> new ResourceNotFoundException("作业不存在"));
    }

    public java.util.List<Assignment> getAllAssignments() {
        log.debug("Fetching all assignments");
        return assignmentRepository.findAll();
    }

    public Assignment updateAssignment(AssignmentUpdateRequest request) {
        log.info("Updating assignment with title: {}", request.getTitle());

        Assignment assignment = assignmentRepository.findById(DEFAULT_ASSIGNMENT_ID)
                .orElseThrow(() -> new ResourceNotFoundException("作业不存在"));

        assignment.setTitle(request.getTitle());
        assignment.setDescription(request.getDescription());
        assignment.setAllowedTypes(request.getAllowedTypes());
        assignment.setMaxFileSizeMb(request.getMaxFileSizeMb());
        assignment.setMaxSubmitTimes(request.getMaxSubmitTimes());

        Assignment saved = assignmentRepository.save(assignment);
        log.info("Assignment updated successfully");

        return saved;
    }

    public Assignment createAssignment(AssignmentUpdateRequest request) {
        log.info("Creating new assignment with title: {}", request.getTitle());

        Assignment assignment = new Assignment();
        assignment.setTitle(request.getTitle());
        assignment.setDescription(request.getDescription());
        assignment.setAllowedTypes(request.getAllowedTypes());
        assignment.setMaxFileSizeMb(request.getMaxFileSizeMb());
        assignment.setMaxSubmitTimes(request.getMaxSubmitTimes());
        assignment.setPublishTime(java.time.LocalDateTime.now());
        assignment.setUpdateTime(java.time.LocalDateTime.now());

        Assignment saved = assignmentRepository.save(assignment);
        log.info("Assignment created successfully with ID: {}", saved.getId());

        return saved;
    }

    public Assignment updateAssignmentById(Long id, AssignmentUpdateRequest request) {
        log.info("Updating assignment {} with title: {}", id, request.getTitle());

        Assignment assignment = assignmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("作业不存在"));

        assignment.setTitle(request.getTitle());
        assignment.setDescription(request.getDescription());
        assignment.setAllowedTypes(request.getAllowedTypes());
        assignment.setMaxFileSizeMb(request.getMaxFileSizeMb());
        assignment.setMaxSubmitTimes(request.getMaxSubmitTimes());
        assignment.setUpdateTime(java.time.LocalDateTime.now());

        Assignment saved = assignmentRepository.save(assignment);
        log.info("Assignment updated successfully");

        return saved;
    }
}
