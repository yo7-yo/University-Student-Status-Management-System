package com.example.studentstatus.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "worker")
public class UserAccount {
    @Id
    @Column(name = "w_id", length = 5)
    public String wId;

    @ManyToOne
    @JoinColumn(name = "r_id")
    public TheRole theRole;

    @Column(name = "w_name", length = 30)
    public String wName;

    @Column(length = 100)
    public String password;
}