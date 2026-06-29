package onlinecourse.repository;
import onlinecourse.entity.*;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import onlinecourse.entity.Enrollment;
public interface EnrollmentRepository extends JpaRepository<Enrollment, Long> {
	List<Enrollment> findByUser(User user);
	List<Enrollment> findByUserId(Long userId);
}