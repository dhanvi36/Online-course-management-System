package onlinecourse.repository;
import org.springframework.data.jpa.repository.JpaRepository;
import onlinecourse.entity.Course;
public interface CourseRepository extends JpaRepository<Course, Long> {
	
}