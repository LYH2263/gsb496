package com.homework.repository;

import com.homework.entity.PlagiarismResult;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface PlagiarismResultRepository extends JpaRepository<PlagiarismResult, Long> {

    List<PlagiarismResult> findByCheckIdOrderBySimilarityScoreDesc(Long checkId);

    List<PlagiarismResult> findBySubmissionIdOrderByCheckTimeDesc(Long submissionId);

    List<PlagiarismResult> findByCheckIdAndRiskLevelOrderBySimilarityScoreDesc(Long checkId, String riskLevel);

    @Query("SELECT p FROM PlagiarismResult p WHERE p.checkId = :checkId AND p.similarityScore >= :threshold ORDER BY p.similarityScore DESC")
    List<PlagiarismResult> findByCheckIdAndSimilarityThreshold(Long checkId, Double threshold);

    @Query("SELECT COUNT(DISTINCT p.submissionId) FROM PlagiarismResult p WHERE p.checkId = :checkId AND p.riskLevel = :riskLevel")
    Integer countDistinctSubmissionByCheckIdAndRiskLevel(Long checkId, String riskLevel);

    void deleteByCheckId(Long checkId);
}
