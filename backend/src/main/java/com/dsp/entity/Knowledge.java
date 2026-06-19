package com.dsp.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "knowledge")
public class Knowledge {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(nullable = false, length = 50)
    private String category;

    @Column(columnDefinition = "TEXT")
    private String content;

    @Column(columnDefinition = "TEXT")
    private String formula;

    @Column(name = "matlab_code", columnDefinition = "TEXT")
    private String matlabCode;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    public Knowledge() {}

    public Knowledge(Long id, String title, String category, String content, String formula, String matlabCode) {
        this.id = id;
        this.title = title;
        this.category = category;
        this.content = content;
        this.formula = formula;
        this.matlabCode = matlabCode;
    }

    @PrePersist
    public void prePersist() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public String getFormula() { return formula; }
    public void setFormula(String formula) { this.formula = formula; }
    public String getMatlabCode() { return matlabCode; }
    public void setMatlabCode(String matlabCode) { this.matlabCode = matlabCode; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
