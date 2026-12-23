package com.example.sportsscheme.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "password_storage")
public class PasswordStorage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "password_text")
    private String passwordText;

    @Column(name = "user_id")
    private Integer userId;

    // getters and setters
    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getPasswordText() { return passwordText; }
    public void setPasswordText(String passwordText) { this.passwordText = passwordText; }
    public Integer getUserId() { return userId; }
    public void setUserId(Integer userId) { this.userId = userId; }
}