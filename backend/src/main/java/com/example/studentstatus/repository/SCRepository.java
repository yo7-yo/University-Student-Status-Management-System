package com.example.studentstatus.repository;

import com.example.studentstatus.entity.SC;
import com.example.studentstatus.entity.SCId;
import com.example.studentstatus.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SCRepository extends JpaRepository<SC, SCId> {
    void deleteByStudent(Student student);
}