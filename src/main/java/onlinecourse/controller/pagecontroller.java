package onlinecourse.controller;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class pagecontroller {

    @GetMapping("/")
    public String root() {
        return "redirect:/dashboard";
    }

    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }
    @GetMapping("/profile")
    public String profile() {
        return "profile";
    }
    @GetMapping("/my-enrollments")
    public String myEnrollments() {
        return "my-enrollments";
    }
    @GetMapping("/manage-courses")
    public String manageCourses() {
        return "manage-courses";
    }

    @GetMapping("/all-users")
    public String allUsers() {
        return "all-users";
    }

    @GetMapping("/all-enrollments")
    public String allEnrollments() {
        return "all-enrollments";
    }
    @GetMapping("/register")
    public String registerPage() {
        return "register";
    }

    @GetMapping("/dashboard")
    public String dashboard(Authentication auth) {

        boolean isAdmin = auth.getAuthorities()
                .stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

        if (isAdmin) {
            return "admin-dashboard";
        }

        return "student-dashboard";
    }

    @GetMapping("/courses-page")
    public String coursesPage() {
        return "courses";
    }
}