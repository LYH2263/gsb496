package com.homework.repository;

import com.homework.entity.CommentTemplate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CommentTemplateRepository extends JpaRepository<CommentTemplate, Long> {
    List<CommentTemplate> findByAssignmentId(Long assignmentId);
    
    List<CommentTemplate> findByDimensionId(Long dimensionId);
    
    List<CommentTemplate> findByAssignmentIdAndDimensionId(Long assignmentId, Long dimensionId);
}
