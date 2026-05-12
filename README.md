# 🎓 LearnFlow — Online Learning Platform

A full-stack Java project built with **Spring Boot + Spring MVC + Thymeleaf**.

---

## 📁 Project Structure

```
learnflow/
├── src/
│   ├── main/
│   │   ├── java/com/learnflow/
│   │   │   ├── LearnFlowApplication.java       # Entry point
│   │   │   ├── config/
│   │   │   │   └── DataSeeder.java             # Seeds 12 courses on startup
│   │   │   ├── controller/
│   │   │   │   ├── HomeController.java         # MVC page controllers
│   │   │   │   └── ApiController.java          # REST JSON endpoints
│   │   │   ├── model/
│   │   │   │   ├── Course.java
│   │   │   │   ├── Lesson.java
│   │   │   │   └── Enrollment.java
│   │   │   ├── repository/
│   │   │   │   ├── CourseRepository.java
│   │   │   │   ├── LessonRepository.java
│   │   │   │   └── EnrollmentRepository.java
│   │   │   └── service/
│   │   │       └── CourseService.java
│   │   └── resources/
│   │       ├── templates/                      # Thymeleaf HTML pages
│   │       │   ├── index.html                  # Home page
│   │       │   ├── courses.html                # Course listing
│   │       │   ├── course-detail.html          # Course detail + lessons
│   │       │   └── my-courses.html             # Dashboard
│   │       ├── static/
│   │       │   ├── css/style.css
│   │       │   └── js/main.js
│   │       └── application.properties
└── pom.xml
```

---

## 🚀 How to Run

### Prerequisites
- Java 17+
- Maven 3.8+

### Steps

```bash
# Clone or unzip the project
cd learnflow

# Run with H2 (no setup needed — works out of the box)
mvn spring-boot:run
```

Open **http://localhost:8080** in your browser.

### H2 Console (inspect the database)
Visit: **http://localhost:8080/h2-console**
- JDBC URL: `jdbc:h2:mem:learnflowdb`
- Username: `sa` | Password: *(empty)*

---

## 🗄️ Switch to MySQL (optional)

1. Create a database:
```sql
CREATE DATABASE learnflowdb;
```

2. In `application.properties`, comment out H2 lines and uncomment MySQL lines:
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/learnflowdb?createDatabaseIfNotExist=true&useSSL=false&serverTimezone=UTC
spring.datasource.username=root
spring.datasource.password=yourpassword
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.MySQL8Dialect
```

---

## 🔌 REST API Endpoints

| Method | URL | Description |
|--------|-----|-------------|
| GET | `/api/courses` | List all courses (`?q=search&level=beginner`) |
| GET | `/api/courses/{id}` | Get single course |
| POST | `/api/courses/{id}/enroll` | Enroll in a course |
| GET | `/api/my-courses` | My enrolled courses |
| POST | `/api/courses/{cid}/lessons/{lid}/toggle` | Mark lesson complete/incomplete |

---

## 📋 Features Implemented

### Phase 1–2 ✅
- Homepage with featured courses and live stats
- Course listing page with search & level filter

### Phase 3 ✅
- Enrollment system (one-click enroll)
- My Courses dashboard

### Phase 4 ✅
- Lesson completion toggling
- Progress bar (percentage tracking)
- Certificate badge on 100% completion

### Phase 5 ✅
- Search (by title, tags, description)
- Filter by level (Beginner / Intermediate / Advanced)
- H2 persistence (swap to MySQL for production)

---

## 🔮 Next Steps (Advanced/Optional)

- **Authentication** — Add Spring Security with mock login/signup
- **Admin Panel** — Add/edit/delete courses via `/admin`
- **Certificate PDF** — Generate downloadable PDF on completion
- **Video Player** — Embed YouTube/HTML5 video per lesson
- **JDBC template** — Add a raw JDBC example alongside JPA

---

## 🛠️ Tech Stack

| Layer | Technology |
|-------|------------|
| Frontend | Thymeleaf, HTML5, CSS3, JavaScript |
| Backend | Java 17, Spring Boot 3.2, Spring MVC |
| ORM | Spring Data JPA + Hibernate |
| Database | H2 (dev) / MySQL (prod) |
| Build | Maven |
