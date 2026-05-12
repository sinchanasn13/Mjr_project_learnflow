package com.learnflow.controller;

import com.learnflow.model.Course;
import com.learnflow.model.Enrollment;
import com.learnflow.model.Lesson;
import com.learnflow.service.CourseService;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Controller
@RequiredArgsConstructor
public class HomeController {

    private final CourseService courseService;

    // Assign a session user ID for demo purposes (replace with real auth later)
    private String getSessionUserId(HttpSession session) {
        String userId = (String) session.getAttribute("userId");
        if (userId == null) {
            userId = "user_" + UUID.randomUUID().toString().substring(0, 8);
            session.setAttribute("userId", userId);
        }
        return userId;
    }

    // -------- Home --------
    @GetMapping("/")
    public String home(Model model, HttpSession session) {
        String userId = getSessionUserId(session);
        List<Course> featured = courseService.getAllCourses().stream().limit(4).toList();
        List<Enrollment> enrollments = courseService.getEnrollmentsForUser(userId);
        long completed = enrollments.stream().filter(Enrollment::isCompleted).count();
        long lessonsTotal = enrollments.stream().mapToLong(e -> e.getCompletedIds().size()).sum();

        model.addAttribute("featured", featured);
        model.addAttribute("enrolledCount", enrollments.size());
        model.addAttribute("completedCount", completed);
        model.addAttribute("lessonsDone", lessonsTotal);
        model.addAttribute("totalCourses", courseService.getAllCourses().size());
        return "index";
    }

    // -------- Course Listing --------
    @GetMapping("/courses")
    public String courses(
            @RequestParam(defaultValue = "") String q,
            @RequestParam(defaultValue = "all") String level,
            Model model,
            HttpSession session
    ) {
        String userId = getSessionUserId(session);
        List<Course> courses = courseService.searchCourses(q, level);
        List<Enrollment> enrollments = courseService.getEnrollmentsForUser(userId);
        List<Long> enrolledIds = enrollments.stream().map(e -> e.getCourse().getId()).toList();

        model.addAttribute("courses", courses);
        model.addAttribute("enrolledIds", enrolledIds);
        model.addAttribute("q", q);
        model.addAttribute("level", level);
        return "courses";
    }

    // -------- Course Detail --------
    @GetMapping("/courses/{id}")
    public String courseDetail(@PathVariable Long id, Model model, HttpSession session) {
        String userId = getSessionUserId(session);
        Course course = courseService.getCourseById(id)
                .orElseThrow(() -> new IllegalArgumentException("Course not found"));
        List<Lesson> lessons = courseService.getLessonsForCourse(id);
        Optional<Enrollment> enrollment = courseService.getEnrollment(userId, id);

        model.addAttribute("course", course);
        model.addAttribute("lessons", lessons);
        model.addAttribute("enrollment", enrollment.orElse(null));
        model.addAttribute("isEnrolled", enrollment.isPresent());
        model.addAttribute("completedIds", enrollment.map(Enrollment::getCompletedIds).orElse(List.of()));
        model.addAttribute("progress", enrollment.map(Enrollment::getProgressPercent).orElse(0));
        return "course-detail";
    }

    // -------- Enroll --------
    @PostMapping("/courses/{id}/enroll")
    public String enroll(@PathVariable Long id, HttpSession session, RedirectAttributes ra) {
        String userId = getSessionUserId(session);
        courseService.enrollUser(userId, id);
        ra.addFlashAttribute("toast", "Successfully enrolled!");
        return "redirect:/courses/" + id;
    }

    // -------- Toggle Lesson --------
    @PostMapping("/courses/{courseId}/lessons/{lessonId}/toggle")
    public String toggleLesson(
            @PathVariable Long courseId,
            @PathVariable Long lessonId,
            HttpSession session,
            RedirectAttributes ra
    ) {
        String userId = getSessionUserId(session);
        Enrollment e = courseService.toggleLessonComplete(userId, courseId, lessonId);
        if (e.isCompleted()) {
            ra.addFlashAttribute("toast", "🎓 Course complete! Certificate earned!");
        }
        return "redirect:/courses/" + courseId;
    }

    // -------- My Courses --------
    @GetMapping("/my-courses")
    public String myCourses(Model model, HttpSession session) {
        String userId = getSessionUserId(session);
        List<Enrollment> enrollments = courseService.getEnrollmentsForUser(userId);
        model.addAttribute("enrollments", enrollments);
        return "my-courses";
    }
}
