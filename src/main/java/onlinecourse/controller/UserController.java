package onlinecourse.controller;
import org.springframework.security.core.Authentication;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
//import onlinecourse.repository.*;
import onlinecourse.entity.*;
import java.util.List;
import onlinecourse.service.*;
@RestController
@RequestMapping("/users")
public class UserController {

	@Autowired
	private UserService userService;
	@GetMapping("/count")
	public long getUserCount() {
	    return userService.getAllUsers().size();
	}
	@PostMapping
	public User createUser(@RequestBody User user) {
	    return userService.saveUser(user);
	}
	@GetMapping("/me")
	public User getMyProfile(Authentication authentication) {

	    String email = authentication.getName();

	    return userService.getUserByEmail(email);
	}
	@GetMapping
	public Object getUsers(Authentication authentication) {

	    // Check role from Spring Security
	    boolean isAdmin = authentication.getAuthorities()
	            .stream()
	            .anyMatch(auth -> auth.getAuthority().equals("ROLE_ADMIN"));

	    if (isAdmin) {
	        return userService.getAllUsers();   // ADMIN gets all users
	    }

	    //  STUDENT gets only own data
	    String email = authentication.getName();
	    return userService.getUserByEmail(email);
	}

	@PutMapping("/{id}")
	public User updateUser(@PathVariable Long id,
	                       @RequestBody User user,
	                       Authentication authentication) {

	    // Logged-in user email
	    String email = authentication.getName();

	    // Fetch logged-in user from DB
	    User loggedInUser = userService.getUserByEmail(email);

	    //  Only allow if ID matches logged-in user
	    if (!loggedInUser.getId().equals(id)) {
	        throw new RuntimeException("You can update only your own profile!");
	    }

	    return userService.updateUser(id, user);
	}

	@DeleteMapping("/{id}")
	public void deleteUser(@PathVariable Long id,
	                       Authentication authentication) {

	    String email = authentication.getName();

	    // Logged-in user
	    User loggedInUser = userService.getUserByEmail(email);

	    //  if ADMIN
	    boolean isAdmin = authentication.getAuthorities()
	            .stream()
	            .anyMatch(auth -> auth.getAuthority().equals("ROLE_ADMIN"));

	    // If NOT admin AND trying to delete someone else → block
	    if (!isAdmin && !loggedInUser.getId().equals(id)) {
	        throw new RuntimeException("You can delete only your own account!");
	    }

	    // Allowed
	    userService.deleteUser(id);
	}
}

