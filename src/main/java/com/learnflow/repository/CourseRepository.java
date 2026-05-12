package com.learnflow.repository;

import com.learnflow.model.Course;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CourseRepository extends JpaRepository<Course, Long> {

    List<Course> findByLevelIgnoreCase(String level);

    @Query("SELECT c FROM Course c WHERE " +
           "LOWER(c.title) LIKE LOWER(CONCAT('%', :q, '%')) OR " +
           "LOWER(c.description) LIKE LOWER(CONCAT('%', :q, '%')) OR " +
           "LOWER(c.tags) LIKE LOWER(CONCAT('%', :q, '%'))")
    List<Course> search(@Param("q") String query);

    @Query("SELECT c FROM Course c WHERE " +
           "(LOWER(c.title) LIKE LOWER(CONCAT('%', :q, '%')) OR " +
           "LOWER(c.tags) LIKE LOWER(CONCAT('%', :q, '%'))) AND " +
           "LOWER(c.level) = LOWER(:level)")
    List<Course> searchByLevel(@Param("q") String query, @Param("level") String level);
}
