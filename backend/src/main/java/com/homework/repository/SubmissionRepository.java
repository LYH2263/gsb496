package com.homework.repository;

import com.homework.entity.Submission;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface SubmissionRepository extends JpaRepository<Submission, Long> {
    List<Submission> findByStudentIdAndAssignmentIdOrderBySubmitTimeDesc(Long studentId, Long assignmentId);

    @Query("SELECT COUNT(s) FROM Submission s WHERE s.studentId = :studentId AND s.assignmentId = :assignmentId")
    Integer countByStudentIdAndAssignmentId(Long studentId, Long assignmentId);

    @Query("SELECT COUNT(s) FROM Submission s WHERE s.studentId = :studentId")
    Long countByStudentId(@Param("studentId") Long studentId);

    List<Submission> findByAssignmentId(Long assignmentId);

    Optional<Submission> findFirstByStudentIdAndAssignmentIdOrderBySubmitTimeDesc(Long studentId, Long assignmentId);

    default Optional<Submission> findLatestByStudentIdAndAssignmentId(Long studentId, Long assignmentId) {
        return findFirstByStudentIdAndAssignmentIdOrderBySubmitTimeDesc(studentId, assignmentId);
    }

    @Query("SELECT DISTINCT s.studentId FROM Submission s WHERE s.assignmentId = :assignmentId")
    List<Long> findDistinctStudentIdsByAssignmentId(Long assignmentId);

    @Query("SELECT s FROM Submission s WHERE s.studentId = :studentId AND s.assignmentId = :assignmentId ORDER BY s.submitTime DESC")
    List<Submission> findHistoryByStudentIdAndAssignmentId(Long studentId, Long assignmentId);

    @Query("SELECT COUNT(DISTINCT s.studentId) FROM Submission s WHERE s.submitTime BETWEEN :startTime AND :endTime")
    Long countDistinctStudentsBySubmitTimeBetween(@Param("startTime") LocalDateTime startTime, @Param("endTime") LocalDateTime endTime);

    @Query("SELECT COUNT(s) FROM Submission s WHERE s.submitTime BETWEEN :startTime AND :endTime")
    Long countBySubmitTimeBetween(@Param("startTime") LocalDateTime startTime, @Param("endTime") LocalDateTime endTime);

    @Query("SELECT COUNT(DISTINCT s.studentId) FROM Submission s")
    Long countDistinctStudents();

    List<Submission> findByStudentIdOrderBySubmitTimeDesc(Long studentId);
}
