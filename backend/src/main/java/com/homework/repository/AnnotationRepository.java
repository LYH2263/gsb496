package com.homework.repository;

import com.homework.entity.Annotation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AnnotationRepository extends JpaRepository<Annotation, Long> {

    List<Annotation> findBySubmissionIdOrderByPageNumberAscCreateTimeAsc(Long submissionId);

    List<Annotation> findBySubmissionIdAndPageNumberOrderByCreateTimeAsc(Long submissionId, Integer pageNumber);

    List<Annotation> findByUserIdOrderByCreateTimeDesc(Long userId);

    void deleteBySubmissionId(Long submissionId);
}
