package com.example.studentstatus.repository;

import com.example.studentstatus.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface StudentRepository extends JpaRepository<Student, String> {
    Optional<Student> findBySId(String sId);
}
