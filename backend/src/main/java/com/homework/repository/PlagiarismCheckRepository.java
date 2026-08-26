package com.homework.repository;

import com.homework.entity.PlagiarismCheck;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface PlagiarismCheckRepository extends JpaRepository<PlagiarismCheck, Long> {

    List<PlagiarismCheck> findByAssignmentIdOrderByStartTimeDesc(Long assignmentId);

    @Query("SELECT p FROM PlagiarismCheck p WHERE p.assignmentId = :assignmentId AND p.status = 'COMPLETED' ORDER BY p.startTime DESC")
    List<PlagiarismCheck> findCompletedByAssignmentId(Long assignmentId);

    Optional<PlagiarismCheck> findFirstByAssignmentIdOrderByStartTimeDesc(Long assignmentId);

    List<PlagiarismCheck> findByStatusInOrderByStartTimeDesc(List<String> statuses);
}
