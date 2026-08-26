package com.homework.repository;

import com.homework.entity.Class;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ClassRepository extends JpaRepository<Class, Long> {
    boolean existsByCode(String code);
    List<Class> findByMajorId(Long majorId);
    List<Class> findByGrade(String grade);
}
