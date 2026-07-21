package com.example.studentstatus.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "class")
public class ClassInfo {
    @Id
    @Column(length = 6)
    public String clId;  // 班号

    @ManyToOne
    @JoinColumn(name = "m_id")
    public Major major;  // 所属专业

    @Column(length = 30)
    public String clName;  // 班级名称

    @Column(length = 2)
    public String clNum;  // 人数
}
