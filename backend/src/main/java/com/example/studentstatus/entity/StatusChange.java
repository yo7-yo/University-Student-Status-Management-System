package com.example.studentstatus.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "stu_mod")
public class StatusChange {
    @Id
    @Column(name = "change_id", length = 12)
    public String changeId;

    @ManyToOne
    @JoinColumn(name = "s_id")
    public Student student;

    @ManyToOne
    @JoinColumn(name = "w_id")
    public UserAccount worker;

    public LocalDateTime cTime;

    @Column(length = 50)
    public String cContent;

    @Column(name = "`old`", length = 50)
    public String old;

    @Column(name = "`new`", length = 50)
    public String new_;

    public LocalDateTime checkDay;

    @Column(length = 10)
    public String checkStstus;

    @Column(length = 100)
    public String opinion;

    @Column(name = "proof_image", length = 200)
    public String proofImage;
}