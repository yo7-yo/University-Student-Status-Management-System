package com.example.studentstatus.repository;

import com.example.studentstatus.entity.StatusChange;
import com.example.studentstatus.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDateTime;
import java.util.List;

public interface StatusChangeRepository extends JpaRepository<StatusChange, String> {

    @Query("SELECT sc FROM StatusChange sc JOIN FETCH sc.student s WHERE sc.cTime BETWEEN :start AND :end " +
           "AND (:cContent IS NULL OR sc.cContent = :cContent) " +
           "AND (:checkStstus IS NULL OR sc.checkStstus = :checkStstus)")
    List<StatusChange> findByYearAndFilters(
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end,
            @Param("cContent") String cContent,
            @Param("checkStstus") String checkStstus);

    @Query("SELECT sc.cContent, COUNT(sc) FROM StatusChange sc WHERE sc.cTime BETWEEN :start AND :end GROUP BY sc.cContent")
    List<Object[]> countByChangeType(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

    @Query("SELECT sc.checkStstus, COUNT(sc) FROM StatusChange sc WHERE sc.cTime BETWEEN :start AND :end GROUP BY sc.checkStstus")
    List<Object[]> countByAuditStatus(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

    @Query("SELECT s.major.belongs, COUNT(DISTINCT s.id) FROM StatusChange sc JOIN sc.student s WHERE sc.cTime BETWEEN :start AND :end GROUP BY s.major.belongs")
    List<Object[]> countByCollege(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

    List<StatusChange> findByStudent_SIdAndCheckStstus(String studentId, String checkStstus);

    void deleteByStudent(Student student);
}
