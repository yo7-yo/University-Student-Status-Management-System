package com.example.studentstatus.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "Major")
public class Major {
    @Id
    @Column(length = 6)
    public String mId;  // 专业代码

    @Column(length = 50)
    public String mName;  // 专业名称

    @Column(length = 50)
    public String belongs;  // 所属学院名称

    public Integer schYear;  // 学制
}
