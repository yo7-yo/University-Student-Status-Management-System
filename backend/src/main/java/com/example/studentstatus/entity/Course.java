package com.example.studentstatus.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "course")
public class Course {
    @Id
    @Column(length = 8)
    public String cId;  // 课程号

    @Column(length = 20)
    public String cName;  // 课程名

    public Double credit;  // 学分

    @Column(length = 10)
    public String cType;  // 课程性质
}
