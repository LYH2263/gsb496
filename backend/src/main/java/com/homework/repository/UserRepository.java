package com.homework.repository;

import com.homework.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;
import java.util.List;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsername(String username);
    List<User> findByClassIdAndRole(Long classId, String role);
    List<User> findByRole(String role);
    long countByClassId(Long classId);
    long countByRole(String role);
}
