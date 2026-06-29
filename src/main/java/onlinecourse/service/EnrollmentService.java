
package onlinecourse.service;

import java.util.List;
import onlinecourse.entity.Enrollment;

public interface EnrollmentService {

    List<Enrollment> getAllEnrollments();

    Enrollment getById(Long id);
    List<Enrollment> getEnrollmentsByUser(Long userId);
    
    Enrollment enroll(Long userId, Long courseId);
    public void deleteEnrollment(Long id,String email);

	Enrollment save(Enrollment enrollment);
}
