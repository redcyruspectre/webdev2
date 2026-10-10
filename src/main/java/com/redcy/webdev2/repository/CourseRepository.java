package com.redcy.webdev2.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.redcy.webdev2.model.Course;

public interface CourseRepository extends JpaRepository<Course, Long> {
}
