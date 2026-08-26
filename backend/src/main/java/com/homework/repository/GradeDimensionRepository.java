package com.homework.repository;

import com.homework.entity.GradeDimension;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface GradeDimensionRepository extends JpaRepository<GradeDimension, Long> {
    List<GradeDimension> findByAssignmentId(Long assignmentId);
}
