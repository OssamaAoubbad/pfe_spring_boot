package net.ossama.smartplatformeteacher.service;

import net.ossama.smartplatformeteacher.Model.Course.CourseResource;
import net.ossama.smartplatformeteacher.repository.CourseResourceRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CourseResourceService {

    @Autowired
    private CourseResourceRepository resourceRepository;

    public List<CourseResource> getAllResources() {
        return resourceRepository.findAll();
    }

    public List<CourseResource> getResourcesByCourseId(Long courseId) {
        return resourceRepository.findByCourseId(courseId);
    }

    public CourseResource save(CourseResource resource) {
        return resourceRepository.save(resource);
    }

    public void deleteById(Long id) {
        resourceRepository.deleteById(id);
    }
}