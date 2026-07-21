package com.example.studentstatus.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "sc")
@IdClass(SCId.class)
public class SC {
    @Id
    @Column(name = "s_id", length = 8)
    public String sId;

    @Id
    @Column(name = "c_id", length = 8)
    public String cId;

    @ManyToOne
    @JoinColumn(name = "s_id", insertable = false, updatable = false)
    public Student student;

    @ManyToOne
    @JoinColumn(name = "c_id", insertable = false, updatable = false)
    public Course course;

    @Column(columnDefinition = "DECIMAL(4,1)")
    public Double score;

    @Column(length = 9)
    public String year;

    @Column(length = 1)
    public String term;
}