package com.example.studentstatus.repository;

import com.example.studentstatus.entity.RewardPunishment;
import com.example.studentstatus.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RewardPunishmentRepository extends JpaRepository<RewardPunishment, String> {
    void deleteByStudent(Student student);
}
