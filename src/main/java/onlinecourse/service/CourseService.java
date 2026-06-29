
package onlinecourse.service;

import java.util.List;
import onlinecourse.entity.Course;

public interface CourseService {
    Course saveCourse(Course c);
    List<Course> getAllCourses();
    Course getCourseById(Long id);
    Course updateCourse(Long id, Course c);
    void deleteCourse(Long id);
}