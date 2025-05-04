package net.ossama.smartplatformeteacher.repository;

import net.ossama.smartplatformeteacher.Model.Course;
import net.ossama.smartplatformeteacher.Model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CourseRepository extends JpaRepository<Course, Long> {
    List<Course> findByUser(User user);
    List<Course> findByUserAndPublished(User user, boolean published);
}