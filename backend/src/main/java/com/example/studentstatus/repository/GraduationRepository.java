package com.example.studentstatus.repository;

import com.example.studentstatus.entity.Graduation;
import com.example.studentstatus.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GraduationRepository extends JpaRepository<Graduation, String> {
    void deleteByStudent(Student student);
}
