package com.example.studentstatus.entity;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "Stu")
public class Student {
    @Id
    @Column(name = "s_id", length = 8)
    public String sId;

    @ManyToOne
    @JoinColumn(name = "m_id")
    public Major major;

    @ManyToOne
    @JoinColumn(name = "cl_id")
    public ClassInfo classInfo;

    @ManyToOne
    @JoinColumn(name = "grad_id")
    public Graduation graduation;

    @Column(name = "s_name", nullable = false, length = 30)
    public String sName;

    @Column(length = 50)
    public String addrress;

    @Column(length = 11)
    public String pnum;

    @Column(name = "s_sex", nullable = false, length = 2)
    public String sSex;

    public LocalDate bornTime;

    @Column(nullable = false)
    public LocalDate time;

    @Column(length = 20)
    public String state;

    @Column(length = 18)
    public String cardId;

    @Column(length = 6)
    public String dormId;

    @Column(length = 10)
    public String face;

    @Column(length = 100)
    public String password;
}