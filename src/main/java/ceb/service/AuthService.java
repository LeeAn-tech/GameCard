package ceb.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import ceb.model.User;
import ceb.repository.UserRepository;

@Service
public class AuthService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UserService userService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public User login(String username, String password) {
        User user = userRepository.findByUsername(username);
        if (user == null || password == null) {
            return null;
        }
        if (user.getPassword().startsWith("$2")) {
            return passwordEncoder.matches(password, user.getPassword()) ? user : null;
        }
        return user.getPassword().equals(password) ? user : null;
    }

    public boolean register(User user) {
        return userService.register(user);
    }

    public boolean isAdmin(User user) {
        return user != null && "ADMIN".equalsIgnoreCase(user.getRole());
    }

    public User findByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    public User findById(Integer id) {
        return userRepository.findById(id);
    }
}
