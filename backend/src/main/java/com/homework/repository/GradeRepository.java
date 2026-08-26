package com.homework.repository;

import com.homework.entity.Grade;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface GradeRepository extends JpaRepository<Grade, Long> {
    List<Grade> findBySubmissionId(Long submissionId);
    
    List<Grade> findByAssignmentIdAndStudentId(Long assignmentId, Long studentId);
    
    List<Grade> findByAssignmentId(Long assignmentId);
    
    @Query("SELECT g FROM Grade g WHERE g.assignmentId = :assignmentId AND g.dimensionId IS NULL")
    List<Grade> findOverallGradesByAssignmentId(@Param("assignmentId") Long assignmentId);
    
    Optional<Grade> findBySubmissionIdAndDimensionId(Long submissionId, Long dimensionId);
    
    @Query("SELECT AVG(g.score) FROM Grade g WHERE g.assignmentId = :assignmentId AND g.dimensionId IS NULL")
    BigDecimal findAverageScoreByAssignmentId(@Param("assignmentId") Long assignmentId);
    
    @Query("SELECT MAX(g.score) FROM Grade g WHERE g.assignmentId = :assignmentId AND g.dimensionId IS NULL")
    BigDecimal findMaxScoreByAssignmentId(@Param("assignmentId") Long assignmentId);
    
    @Query("SELECT MIN(g.score) FROM Grade g WHERE g.assignmentId = :assignmentId AND g.dimensionId IS NULL")
    BigDecimal findMinScoreByAssignmentId(@Param("assignmentId") Long assignmentId);
    
    @Query("SELECT AVG(g.score) FROM Grade g WHERE g.studentId = :studentId AND g.dimensionId IS NULL")
    BigDecimal findAverageScoreByStudentId(@Param("studentId") Long studentId);
    
    List<Grade> findByStudentIdAndDimensionIdIsNullOrderByCreateTimeDesc(Long studentId);
}
