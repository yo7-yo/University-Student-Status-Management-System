package com.example.studentstatus.repository;

import com.example.studentstatus.entity.Major;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MajorRepository extends JpaRepository<Major, String> {
    Major findByMName(String mName);
}
