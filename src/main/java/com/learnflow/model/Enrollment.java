package com.learnflow.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "enrollments")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Enrollment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // For Phase 1/2 we use a simple session-based user identifier.
    // Replace with a proper User entity when adding authentication.
    private String sessionUserId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "course_id", nullable = false)
    private Course course;

    private LocalDateTime enrolledAt;

    // Stores completed lesson IDs as comma-separated string e.g. "1,3,5"
    @Column(length = 2000)
    @Builder.Default
    private String completedLessonIds = "";

    @PrePersist
    protected void onCreate() {
        enrolledAt = LocalDateTime.now();
    }

    public List<Long> getCompletedIds() {
        List<Long> ids = new ArrayList<>();
        if (completedLessonIds != null && !completedLessonIds.isBlank()) {
            for (String s : completedLessonIds.split(",")) {
                try { ids.add(Long.parseLong(s.trim())); } catch (NumberFormatException ignored) {}
            }
        }
        return ids;
    }

    public int getProgressPercent() {
        int total = course.getLessonCount();
        if (total == 0) return 0;
        return (int) Math.round((getCompletedIds().size() * 100.0) / total);
    }

    public boolean isCompleted() {
        return getProgressPercent() == 100;
    }
}
