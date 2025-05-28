package net.ossama.smartplatformeteacher.repository;

import net.ossama.smartplatformeteacher.Model.Course.Course;
import net.ossama.smartplatformeteacher.Model.User.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CourseRepository extends JpaRepository<Course, Long> {
    List<Course> findByUser(User user);
    List<Course> findByUserAndPublished(User user, boolean published);

    List<Course> findByUserId(Long userId);

    @Query("SELECT c FROM Course c LEFT JOIN FETCH c.resources WHERE c.user.id = :userId")
    List<Course> findCoursesWithResourcesByUserId(@Param("userId") Long userId);


        // Méthode de recherche de cours
        @Query("SELECT c FROM Course c WHERE " +
                "LOWER(c.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
                "LOWER(c.description) LIKE LOWER(CONCAT('%', :keyword, '%'))")
        List<Course> searchCourses(@Param("keyword") String keyword);
    }
