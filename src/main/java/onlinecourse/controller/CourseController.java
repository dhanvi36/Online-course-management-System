package onlinecourse.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import onlinecourse.service.*;
import onlinecourse.entity.*;
import java.util.List;
@RestController
@RequestMapping("/courses")
public class CourseController {

    @Autowired
    private CourseService courseService;
    @GetMapping("/count")
    public long getCourseCount() {
        return courseService.getAllCourses().size();
    }
    @PostMapping("/add")
    public Course createCourse(@RequestBody Course c) {
        return courseService.saveCourse(c);
    }
    @GetMapping("/test")
    public String test() {
        return "Working!";
    }
    @GetMapping
    public List<Course> getAllCourses() {
        return courseService.getAllCourses();
    }

    @PutMapping("/{id}")
    public Course updateCourse(@PathVariable Long id, @RequestBody Course c) {
        return courseService.updateCourse(id, c);
    }

    @DeleteMapping("/{id}")
    public void deleteCourse(@PathVariable Long id) {
        courseService.deleteCourse(id);
    }
}
