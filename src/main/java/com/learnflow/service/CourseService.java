package com.learnflow.service;

import com.learnflow.model.Course;
import com.learnflow.model.Enrollment;
import com.learnflow.model.Lesson;
import com.learnflow.repository.CourseRepository;
import com.learnflow.repository.EnrollmentRepository;
import com.learnflow.repository.LessonRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@RequiredArgsConstructor
public class CourseService {

    private final CourseRepository courseRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final LessonRepository lessonRepository;

    // ---------- Courses ----------

    public List<Course> getAllCourses() {
        return courseRepository.findAll();
    }

    public List<Course> getCoursesByLevel(String level) {
        return courseRepository.findByLevelIgnoreCase(level);
    }

    public List<Course> searchCourses(String query, String level) {
        if (query == null || query.isBlank()) {
            return (level == null || level.equals("all"))
                    ? courseRepository.findAll()
                    : courseRepository.findByLevelIgnoreCase(level);
        }
        return (level == null || level.equals("all"))
                ? courseRepository.search(query)
                : courseRepository.searchByLevel(query, level);
    }

    public Optional<Course> getCourseById(Long id) {
        return courseRepository.findById(id);
    }

    public Course saveCourse(Course course) {
        return courseRepository.save(course);
    }

    public void deleteCourse(Long id) {
        courseRepository.deleteById(id);
    }

    // ---------- Lessons ----------

    public List<Lesson> getLessonsForCourse(Long courseId) {
        return lessonRepository.findByCourseIdOrderByLessonOrder(courseId);
    }

    // ---------- Enrollment ----------

    @Transactional
    public Enrollment enrollUser(String sessionUserId, Long courseId) {
        if (enrollmentRepository.existsBySessionUserIdAndCourseId(sessionUserId, courseId)) {
            return enrollmentRepository.findBySessionUserIdAndCourseId(sessionUserId, courseId).orElseThrow();
        }
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new NoSuchElementException("Course not found: " + courseId));
        Enrollment e = Enrollment.builder()
                .sessionUserId(sessionUserId)
                .course(course)
                .completedLessonIds("")
                .build();
        return enrollmentRepository.save(e);
    }

    public List<Enrollment> getEnrollmentsForUser(String sessionUserId) {
        return enrollmentRepository.findBySessionUserId(sessionUserId);
    }

    public Optional<Enrollment> getEnrollment(String sessionUserId, Long courseId) {
        return enrollmentRepository.findBySessionUserIdAndCourseId(sessionUserId, courseId);
    }

    @Transactional
    public Enrollment toggleLessonComplete(String sessionUserId, Long courseId, Long lessonId) {
        Enrollment enrollment = enrollmentRepository
                .findBySessionUserIdAndCourseId(sessionUserId, courseId)
                .orElseThrow(() -> new IllegalStateException("Not enrolled in course " + courseId));

        List<Long> completed = new ArrayList<>(enrollment.getCompletedIds());
        if (completed.contains(lessonId)) {
            completed.remove(lessonId);
        } else {
            completed.add(lessonId);
        }
        enrollment.setCompletedLessonIds(
            completed.isEmpty() ? "" : String.join(",", completed.stream().map(String::valueOf).toList())
        );
        return enrollmentRepository.save(enrollment);
    }

    public boolean isEnrolled(String sessionUserId, Long courseId) {
        return enrollmentRepository.existsBySessionUserIdAndCourseId(sessionUserId, courseId);
    }

    public long countEnrollments(String sessionUserId) {
        return enrollmentRepository.countBySessionUserId(sessionUserId);
    }
}
