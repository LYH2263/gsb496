package com.homework.repository;

import com.homework.entity.ExtensionRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ExtensionRequestRepository extends JpaRepository<ExtensionRequest, Long> {
    List<ExtensionRequest> findByAssignmentIdAndStudentId(Long assignmentId, Long studentId);
    List<ExtensionRequest> findByAssignmentId(Long assignmentId);
    List<ExtensionRequest> findByStudentId(Long studentId);
    List<ExtensionRequest> findByStatus(ExtensionRequest.RequestStatus status);
    List<ExtensionRequest> findByAssignmentIdAndStatus(Long assignmentId, ExtensionRequest.RequestStatus status);
    List<ExtensionRequest> findByStudentIdAndStatus(Long studentId, ExtensionRequest.RequestStatus status);
}
