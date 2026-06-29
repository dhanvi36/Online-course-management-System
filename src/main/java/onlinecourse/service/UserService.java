
package onlinecourse.service;

import java.util.List;
import onlinecourse.entity.User;

public interface UserService {
    User saveUser(User user);
    List<User> getAllUsers();
    User getUserById(Long id);
    User updateUser(Long id, User user);
    void deleteUser(Long id);
    User getUserByEmail(String email);
}