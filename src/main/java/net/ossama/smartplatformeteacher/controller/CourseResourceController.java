package net.ossama.smartplatformeteacher.controller;

import net.ossama.smartplatformeteacher.Model.Course.CourseResource;
import net.ossama.smartplatformeteacher.service.CourseResourceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/course-resources")
@CrossOrigin(origins = "http://localhost:5173")
public class CourseResourceController {

    @Autowired
    private CourseResourceService resourceService;

    @GetMapping
    public List<CourseResource> getAllResources() {
        return resourceService.getAllResources();
    }

    @GetMapping("/course/{courseId}")
    public List<CourseResource> getResourcesByCourse(@PathVariable("courseId") Long courseId) {
        return resourceService.getResourcesByCourseId(courseId);
    }

    @PostMapping
    public CourseResource create(@RequestBody CourseResource resource) {
        return resourceService.save(resource);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable("id") Long id) {
        resourceService.deleteById(id);
    }
}
