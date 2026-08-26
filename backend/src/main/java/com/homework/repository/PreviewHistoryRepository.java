package com.homework.repository;

import com.homework.entity.PreviewHistory;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PreviewHistoryRepository extends JpaRepository<PreviewHistory, Long> {

    List<PreviewHistory> findByUserIdOrderByPreviewTimeDesc(Long userId);

    @Query("SELECT ph FROM PreviewHistory ph WHERE ph.userId = :userId ORDER BY ph.previewTime DESC")
    List<PreviewHistory> findRecentByUserId(@Param("userId") Long userId, Pageable pageable);

    List<PreviewHistory> findBySubmissionIdOrderByPreviewTimeDesc(Long submissionId);

    @Query("SELECT DISTINCT ph.submissionId FROM PreviewHistory ph WHERE ph.userId = :userId ORDER BY MAX(ph.previewTime) DESC")
    List<Long> findRecentlyViewedSubmissionIds(@Param("userId") Long userId, Pageable pageable);

    void deleteBySubmissionId(Long submissionId);
}
