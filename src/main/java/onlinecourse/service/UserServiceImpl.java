package onlinecourse.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import onlinecourse.entity.User;
import onlinecourse.repository.UserRepository;

@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private BCryptPasswordEncoder encoder;
   
    @Override
    public User saveUser(User user) {
        user.setPassword(encoder.encode(user.getPassword()));
        return userRepository.save(user);
    }
    @Override
    public User getUserByEmail(String email) {
        return userRepository.findByEmail(email);
    }
    @Override
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    @Override
    public User getUserById(Long id) {
        return userRepository.findById(id).orElse(null);
    }

    @Override
    public User updateUser(Long id, User user) {

        User existing = userRepository.findById(id).orElse(null);

        if (existing != null) {
            existing.setName(user.getName());
            existing.setEmail(user.getEmail());

            // Encode password again
            existing.setPassword(encoder.encode(user.getPassword()));

            //existing.setRole(user.getRole());

            return userRepository.save(existing);
        }

        return null;
    }

	@Override
	public void deleteUser(Long id) {
	    if (userRepository.existsById(id)) {
	        userRepository.deleteById(id);
	        System.out.println("User deleted successfully");
	    } else {
	        System.out.println("User not found");
	    }
	}
}