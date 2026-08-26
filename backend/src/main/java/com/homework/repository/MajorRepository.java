package com.homework.repository;

import com.homework.entity.Major;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MajorRepository extends JpaRepository<Major, Long> {
    boolean existsByCode(String code);
    List<Major> findByDepartmentId(Long departmentId);
}
