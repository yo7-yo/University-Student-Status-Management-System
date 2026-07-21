package com.example.studentstatus.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "graduation")
public class Graduation {
    @Id
    @Column(name = "grad_id", length = 9)
    public String gradId;

    @ManyToOne
    @JoinColumn(name = "s_id")
    public Student student;

    @ManyToOne
    @JoinColumn(name = "w_id")
    public UserAccount worker;

    public LocalDateTime gradDate;

    @Column(length = 10)
    public String conclusion;

    @Column(name = "diploma_no", length = 18)
    public String diplomaNo;

    @Column(name = "thesis_status", length = 10)
    public String thesisStatus;

    @Column(name = "check_status", length = 10)
    public String checkStatus;
}