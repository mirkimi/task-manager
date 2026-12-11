package com.project.tms.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

@Data
@Entity
@Table(name = "tms_users")
public class UserEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "username", nullable = false, unique = true)
    private String username;

    // BCrypt hash, never the plain password
    @Column(name = "password", nullable = false)
    private String password;

    // Role name without the "ROLE_" prefix, e.g. USER or ADMIN
    @Column(name = "role", nullable = false)
    private String role;
}
