package com.defecttracker.defect_tracking_system.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "comments")
@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class Comment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String content;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "defect_id")
    @JsonIgnoreProperties({"comments", "reportedBy", "assignedTo", "hibernateLazyInitializer"})
    private Defect defect;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "user_id")
    @JsonIgnoreProperties({"password", "email", "createdAt", "reportedDefects", "assignedDefects", "hibernateLazyInitializer"})
    private User author;

    @Column(name = "created_at")
    private LocalDateTime createdAt = LocalDateTime.now();
}