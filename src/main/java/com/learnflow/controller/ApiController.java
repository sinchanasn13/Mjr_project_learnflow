package com.learnflow.controller;

import com.learnflow.model.Course;
import com.learnflow.model.Enrollment;
import com.learnflow.service.CourseService;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * REST API endpoints — useful if you later add a React/mobile frontend.
 * All endpoints return JSON.
 */
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ApiController {

    private final CourseService courseService;

    private String getSessionUserId(HttpSession session) {
        String userId = (String) session.getAttribute("userId");
        if (userId == null) {
            userId = "user_" + UUID.randomUUID().toString().substring(0, 8);
            session.setAttribute("userId", userId);
        }
        return userId;
    }

    // GET /api/courses
    @GetMapping("/courses")
    public List<Course> getCourses(
            @RequestParam(defaultValue = "") String q,
            @RequestParam(defaultValue = "all") String level
    ) {
        return courseService.searchCourses(q, level);
    }

    // GET /api/courses/{id}
    @GetMapping("/courses/{id}")
    public ResponseEntity<Course> getCourse(@PathVariable Long id) {
        return courseService.getCourseById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // POST /api/courses/{id}/enroll
    @PostMapping("/courses/{id}/enroll")
    public ResponseEntity<Map<String, Object>> enroll(@PathVariable Long id, HttpSession session) {
        String userId = getSessionUserId(session);
        Enrollment e = courseService.enrollUser(userId, id);
        return ResponseEntity.ok(Map.of(
                "enrolled", true,
                "courseId", id,
                "progress", e.getProgressPercent()
        ));
    }

    // GET /api/my-courses
    @GetMapping("/my-courses")
    public List<Map<String, Object>> getMyCourses(HttpSession session) {
        String userId = getSessionUserId(session);
       return courseService.getEnrollmentsForUser(userId)
        .stream()
        .map(e -> {
            Map<String, Object> map = new HashMap<>();
            map.put("courseId", e.getCourse().getId());
            map.put("title", e.getCourse().getTitle());
            map.put("progress", e.getProgressPercent());
            map.put("completed", e.isCompleted());
            map.put("completedLessons", e.getCompletedIds().size());
            map.put("totalLessons", e.getCourse().getLessonCount());
            return map;
        })
        .toList();
               
    }

    // POST /api/courses/{courseId}/lessons/{lessonId}/toggle
    @PostMapping("/courses/{courseId}/lessons/{lessonId}/toggle")
    public ResponseEntity<Map<String, Object>> toggleLesson(
            @PathVariable Long courseId,
            @PathVariable Long lessonId,
            HttpSession session
    ) {
        String userId = getSessionUserId(session);
        Enrollment e = courseService.toggleLessonComplete(userId, courseId, lessonId);
        return ResponseEntity.ok(Map.of(
                "progress", e.getProgressPercent(),
                "completed", e.isCompleted(),
                "completedIds", e.getCompletedIds()
        ));
    }
}
