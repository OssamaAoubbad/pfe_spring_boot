package net.ossama.smartplatformeteacher.repository;


import net.ossama.smartplatformeteacher.Model.Course.CourseResource;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface CourseResourceRepository extends JpaRepository<CourseResource, Long> {
    List<CourseResource> findByCourseId(Long courseId);
}
