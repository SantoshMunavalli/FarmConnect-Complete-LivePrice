package com.farmconnect.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name="users")
public class User {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(name="full_name", nullable=false, length=120) private String fullName;
    @Column(nullable=false, unique=true, length=10) private String mobile;
    @Column(name="password_hash", nullable=false, length=100) private String passwordHash;
    @Enumerated(EnumType.STRING) @Column(nullable=false, length=20) private Role role;
    @Column(name="created_at", insertable=false, updatable=false) private Instant createdAt;
    protected User() {}
    public User(String fullName, String mobile, String passwordHash, Role role) {
        this.fullName=fullName; this.mobile=mobile; this.passwordHash=passwordHash; this.role=role;
    }
    public Long getId(){return id;} public String getFullName(){return fullName;}
    public String getMobile(){return mobile;} public String getPasswordHash(){return passwordHash;}
    public Role getRole(){return role;} public Instant getCreatedAt(){return createdAt;}
}