package com.learnflow.config;

import com.learnflow.model.Course;
import com.learnflow.model.Lesson;
import com.learnflow.repository.CourseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final CourseRepository courseRepository;

    @Override
    public void run(String... args) {
        if (courseRepository.count() > 0) return; // already seeded

        List<CourseData> data = List.of(
            new CourseData("Java Spring Boot Fundamentals", "Master the Spring Boot framework from setup to REST APIs, dependency injection, and database integration.", "☕", "beginner", "12h", "Java,Spring,REST,Backend",
                List.of("Spring Boot Setup","Maven & Gradle","Dependency Injection","REST Controllers","Application Properties","Spring Data JPA","H2 In-Memory DB","CRUD Operations","Exception Handling","Unit Testing","Actuator & Monitoring","Deployment Basics")),
            new CourseData("Full Stack React + Spring", "Build complete web applications connecting a React frontend to a Spring Boot backend via REST APIs.", "⚛️", "intermediate", "18h", "React,Spring,Full Stack,JWT",
                List.of("Project Architecture","React Setup with Vite","Axios HTTP Client","Spring CORS Config","State Management","JWT Authentication","Protected Routes","Form Handling","Error Boundaries","Deployment to Cloud","Dockerization","CI/CD Pipeline")),
            new CourseData("MySQL & JDBC Deep Dive", "Learn relational database design, SQL queries, stored procedures, and JDBC integration with Java apps.", "🗄️", "beginner", "10h", "MySQL,JDBC,SQL,Database",
                List.of("DB Design Principles","ER Diagrams","SQL DDL & DML","Joins & Aggregates","Indexes & Performance","Transactions","JDBC Driver Setup","PreparedStatements","ResultSet Handling","Connection Pooling")),
            new CourseData("Microservices with Spring Cloud", "Architect and deploy distributed microservices using Spring Cloud, Eureka, Feign, and API Gateway.", "🌐", "advanced", "22h", "Microservices,Spring Cloud,Docker,K8s",
                List.of("Microservices Architecture","Service Discovery","Feign Clients","API Gateway","Load Balancing","Circuit Breaker","Config Server","Distributed Tracing","Message Queues","Kubernetes Intro","Health Checks","Security Patterns")),
            new CourseData("Data Structures & Algorithms", "Crack coding interviews with comprehensive coverage of DSA concepts implemented in Java.", "🧮", "intermediate", "16h", "DSA,Algorithms,Interviews,Java",
                List.of("Arrays & Strings","LinkedLists","Stacks & Queues","Trees & BST","Heap & PriorityQueue","Graphs","BFS & DFS","Dynamic Programming","Greedy Algorithms","Sorting Algorithms","Searching Algorithms","Complexity Analysis")),
            new CourseData("Docker & Kubernetes Essentials", "Containerize applications and orchestrate them at scale using Docker and Kubernetes.", "🐳", "advanced", "14h", "Docker,Kubernetes,DevOps,Cloud",
                List.of("Docker Architecture","Writing Dockerfiles","Docker Compose","Container Networking","Volume Management","K8s Architecture","Pods & Deployments","Services & Ingress","ConfigMaps & Secrets","Helm Charts","Rolling Updates","Monitoring with Prometheus")),
            new CourseData("HTML, CSS & JavaScript Basics", "A complete beginner's path to building beautiful, interactive web pages from scratch.", "🎨", "beginner", "8h", "HTML,CSS,JavaScript,Frontend",
                List.of("HTML Structure","Semantic Tags","CSS Selectors","Flexbox Layout","Grid System","Responsive Design","JavaScript Basics","DOM Manipulation","Event Handling","Fetch API","Local Storage","Project: Portfolio Site")),
            new CourseData("Spring Security & OAuth2", "Secure your Spring applications with JWT tokens, OAuth2, role-based access, and best practices.", "🔐", "advanced", "15h", "Security,OAuth2,JWT,Spring",
                List.of("Security Architecture","Authentication vs Authorization","Spring Security Config","UserDetailsService","Password Encoding","JWT Token Flow","OAuth2 Basics","Google Login","Role-Based Access","Method Security","CSRF Protection","Security Testing")),
            new CourseData("Hibernate & JPA Mastery", "Deep dive into ORM with Hibernate, entity relationships, caching, and advanced query techniques.", "🔗", "intermediate", "13h", "Hibernate,JPA,ORM,Database",
                List.of("ORM Concepts","Entity Mapping","Relationships: OneToMany","ManyToMany Joins","Cascade Types","JPQL Queries","Criteria API","Named Queries","1st & 2nd Level Cache","Lazy vs Eager Loading","Batch Processing","Optimistic Locking")),
            new CourseData("Reactive Programming with WebFlux", "Build non-blocking, reactive web applications using Project Reactor and Spring WebFlux.", "⚡", "advanced", "17h", "WebFlux,Reactive,Project Reactor,Non-Blocking",
                List.of("Reactive Manifesto","Mono & Flux","Operators & Transformations","WebFlux Controllers","Reactive Repositories","R2DBC Driver","Backpressure","Error Handling","Testing Reactive Code","WebClient","SSE Streaming","Performance Tuning")),
            new CourseData("Git & GitHub for Teams", "Version control workflows, branching strategies, pull requests, CI/CD integration, and collaboration best practices.", "🌿", "beginner", "6h", "Git,GitHub,CI/CD,DevOps",
                List.of("Git Basics","Staging & Commits","Branching & Merging","Rebase vs Merge","Pull Requests","Code Reviews","GitHub Actions","Branch Protection","Git Hooks","Monorepo Strategies","Semantic Versioning","Release Management")),
            new CourseData("System Design Interview Prep", "Master scalability, database choices, caching, load balancing, and design case studies for senior roles.", "🏗️", "intermediate", "20h", "System Design,Architecture,Interviews,Scalability",
                List.of("Design Principles","Scalability Patterns","CAP Theorem","SQL vs NoSQL","Caching with Redis","Message Queues","Rate Limiting","CDN & Load Balancers","URL Shortener Design","Twitter Timeline Design","Uber Backend Design","Mock Interview Session"))
        );

        for (CourseData d : data) {
            Course course = Course.builder()
                .title(d.title()).description(d.desc()).emoji(d.emoji())
                .level(d.level()).duration(d.duration()).tags(d.tags())
                .build();

            int order = 1;
            for (String lessonTitle : d.lessons()) {
                Lesson lesson = Lesson.builder()
                    .title(lessonTitle)
                    .durationMinutes(8 + (int)(Math.random() * 15))
                    .lessonOrder(order++)
                    .course(course)
                    .build();
                course.getLessons().add(lesson);
            }
            courseRepository.save(course);
        }

        System.out.println("✅ LearnFlow: Seeded " + courseRepository.count() + " courses.");
    }

    record CourseData(String title, String desc, String emoji, String level,
                      String duration, String tags, List<String> lessons) {}
}
