
package onlinecourse.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

import onlinecourse.entity.Course;
import onlinecourse.repository.CourseRepository;

@Service
public class CourseServiceImpl implements CourseService {

    @Autowired
    private CourseRepository courseRepository;

    @Override
    public Course saveCourse(Course c) {
        return courseRepository.save(c);
    }

    @Override
    public List<Course> getAllCourses() {
        return courseRepository.findAll();
    }

    @Override
    public Course getCourseById(Long id) {
        return courseRepository.findById(id).orElse(null);
    }

    @Override
    public Course updateCourse(Long id, Course c) {
        Course existing = courseRepository.findById(id).orElse(null);
        if (existing != null) {
            existing.setTitle(c.getTitle());
            existing.setDescription(c.getDescription());
            return courseRepository.save(existing);
        }
        return null;
    }

    @Override
    public void deleteCourse(Long id) {
        courseRepository.deleteById(id);
    }
}