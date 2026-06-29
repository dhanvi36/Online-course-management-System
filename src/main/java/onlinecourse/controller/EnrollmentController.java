
package onlinecourse.controller;


import onlinecourse.entity.*;
import onlinecourse.service.*;
import org.springframework.security.core.Authentication;
//import org.apache.tomcat.util.net.openssl.ciphers.Authentication;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
@RestController
@RequestMapping("/enrollments")
public class EnrollmentController {
	@Autowired
	private UserService userService;
    @Autowired
    private EnrollmentService enrollmentService;
    @GetMapping("/count")
    public long getEnrollmentCount() {
        return enrollmentService.getAllEnrollments().size();
    }
    @GetMapping("/my-count")
    public int myEnrollmentCount(Authentication authentication){

        String email =
                authentication.getName();

        User user =
                userService.getUserByEmail(email);

        return enrollmentService
                .getEnrollmentsByUser(user.getId())
                .size();
    }
    @PostMapping
    public Enrollment enroll(@RequestBody Enrollment enrollment,
                             Authentication authentication) {

        String email = authentication.getName();
        User loggedInUser = userService.getUserByEmail(email);

        //  Force logged-in user
        enrollment.setUser(loggedInUser);

        return enrollmentService.save(enrollment);
    }
   

    @GetMapping
    public List<Enrollment> getEnrollments(Authentication authentication) {

        String email = authentication.getName();

        boolean isAdmin = authentication.getAuthorities()
                .stream()
                .anyMatch(auth -> auth.getAuthority().equals("ROLE_ADMIN"));

        // ADMIN  all data
        if (isAdmin) {
            return enrollmentService.getAllEnrollments();
        }

        //  STUDENT  own data
        User user = userService.getUserByEmail(email);
        return enrollmentService.getEnrollmentsByUser(user.getId());
    }

   

   
    @DeleteMapping("/{id}")
    public void unenroll(@PathVariable Long id,
                         Authentication authentication) {

        String email = authentication.getName();

        User loggedInUser = userService.getUserByEmail(email);

        Enrollment enrollment = enrollmentService.getById(id);

        if (!enrollment.getUser().getId().equals(loggedInUser.getId())) {
            throw new RuntimeException("You can delete only your own enrollment!");
        }

        enrollmentService.deleteEnrollment(id,email);
    }
}
