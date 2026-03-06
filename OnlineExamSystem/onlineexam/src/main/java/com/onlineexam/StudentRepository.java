package com.onlineexam;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface StudentRepository extends JpaRepository<Student, Long> {

    // Find student by email (used for login)
    Optional<Student> findByEmail(String email);

}