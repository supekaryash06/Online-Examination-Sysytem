package com.onlineexam;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ResultRepository extends JpaRepository<Result, Long> {

    // Get all results of a specific student
    List<Result> findByStudent(Student student);

    // Get results of a specific exam
    List<Result> findByExam(Exam exam);

}