package ceb.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import ceb.model.User;
import ceb.repository.UserRepository;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public boolean register(User user) {
        if (user == null || user.getUsername() == null || user.getPassword() == null || user.getEmail() == null) {
            return false;
        }
        if (userRepository.findByUsername(user.getUsername().trim()) != null) {
            return false;
        }
        if (userRepository.findByEmail(user.getEmail().trim()) != null) {
            return false;
        }
        user.setUsername(user.getUsername().trim());
        user.setEmail(user.getEmail().trim());
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setRole("USER");
        user.setStatus("ACTIVE");
        user.setWalletBalance(new java.math.BigDecimal("500000"));
        return userRepository.save(user) > 0;
    }

    public User findByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    public User findById(Integer id) {
        return userRepository.findById(id);
    }

    public boolean updateProfile(Integer userId, String email, String newRawPassword) {
        User existing = userRepository.findById(userId);
        if (existing == null) {
            return false;
        }
        existing.setEmail(email.trim());
        if (newRawPassword != null && !newRawPassword.isBlank()) {
            existing.setPassword(passwordEncoder.encode(newRawPassword));
        }
        return userRepository.update(existing) > 0;
    }
}
