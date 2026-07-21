package com.example.studentstatus.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "the_role")
public class TheRole {
    @Id
    @Column(length = 4)
    public String rId;  // 角色id

    @Column(length = 20)
    public String rName;  // 角色名称

    @Column(length = 100)
    public String rIndicate;  // 角色说明
}
