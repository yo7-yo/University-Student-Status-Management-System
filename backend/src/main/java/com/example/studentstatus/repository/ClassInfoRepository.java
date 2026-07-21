package com.example.studentstatus.repository;

import com.example.studentstatus.entity.ClassInfo;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ClassInfoRepository extends JpaRepository<ClassInfo, String> {
    ClassInfo findByClName(String clName);
    java.util.List<ClassInfo> findByMajor_MId(String mId);
}
