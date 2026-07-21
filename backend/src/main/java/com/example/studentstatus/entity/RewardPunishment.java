package com.example.studentstatus.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.time.LocalDateTime;

@Entity
@Table(name = "pun_pri")
public class RewardPunishment {
    @Id
    @Column(length = 9)
    public String pId;  // 奖惩号

    @ManyToOne(optional = false)
    @JoinColumn(name = "s_id")
    public Student student;  // 学生

    @ManyToOne
    @JoinColumn(name = "w_id")
    public UserAccount worker;  // 登记工作人员

    @Column(length = 30)
    public String pName;  // 奖惩名称

    @Column(length = 100)
    public String plan;  // 奖惩方案

    public LocalDateTime happenDay;  // 发生日期（原始SQL：DATETIME）

    @Column(length = 10)
    public String pType;  // 奖惩类型

    @Column(length = 10)
    public String pGrade;  // 奖惩等级

    @Column(length = 20)
    public String duration;  // 处分持续时间
}
