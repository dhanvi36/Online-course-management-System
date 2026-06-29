
package onlinecourse.service;
import onlinecourse.entity.*;
import onlinecourse.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

import onlinecourse.entity.Enrollment;
import onlinecourse.enums.Role;
import onlinecourse.repository.EnrollmentRepository;

@Service
public class EnrollmentServiceimpl implements EnrollmentService {

    @Autowired
    private EnrollmentRepository enrollmentRepository;

    @Autowired
    private UserRepository userRepository;   // ✅ add this

    @Autowired
    private CourseRepository courseRepository; // ✅ add this
    @Override
    public Enrollment getById(Long id) {
        return enrollmentRepository.findById(id).orElse(null);
    }

    @Override
    public List<Enrollment> getEnrollmentsByUser(Long userId) {
        return enrollmentRepository.findByUserId(userId);
    }

    @Override
    public Enrollment enroll(Long userId, Long courseId) {

        User user = userRepository.findById(userId).orElseThrow();
        Course course = courseRepository.findById(courseId).orElseThrow();

        // Only STUDENT can enroll
        if (user.getRole() != Role.ROLE_STUDENT) {
            throw new RuntimeException("Only students can enroll!");
        }

        Enrollment enrollment = new Enrollment();
        enrollment.setUser(user);
        enrollment.setCourse(course);
        enrollment.setEnrollmentDate(LocalDate.now());

        return enrollmentRepository.save(enrollment);
    }

    @Override
    public List<Enrollment> getAllEnrollments() {
        return enrollmentRepository.findAll();
    }
    @Override
    public Enrollment save(Enrollment enrollment) {
        return enrollmentRepository.save(enrollment);
    }
    @Override
    public void deleteEnrollment(Long id, String email) {

        Enrollment enrollment = enrollmentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Enrollment not found"));

        //  CHECK: logged-in user must be owner
        if (!enrollment.getUser().getEmail().equals(email)) {
            throw new RuntimeException("You can delete only your own enrollment!");
        }

        enrollmentRepository.deleteById(id);
    }

	
}