package com.example.Web_Based.Advertising.Agency.service;

import com.example.Web_Based.Advertising.Agency.model.Role;
import com.example.Web_Based.Advertising.Agency.model.User;
import com.example.Web_Based.Advertising.Agency.repository.UserRepository;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import java.util.List;
import java.util.Optional;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public Optional<User> findByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    @Transactional
    public User registerClient(@Valid User user, @NotBlank String rawPassword) {
        // Check if username already exists
        if (userRepository.existsByUsername(user.getUsername())) {
            throw new RuntimeException("Username already exists");
        }
        
        // Check if email already exists
        if (userRepository.existsByEmail(user.getEmail())) {
            throw new RuntimeException("Email already exists");
        }
        
        user.setPassword(passwordEncoder.encode(rawPassword));
        user.setRole(Role.CLIENT);
        user.setEnabled(true);
        return userRepository.save(user);
    }

    @Transactional
    public User updateProfile(@Valid User userUpdates) {
        User existing = userRepository.findById(userUpdates.getId()).orElseThrow();
        existing.setUsername(userUpdates.getUsername());
        existing.setEmail(userUpdates.getEmail());
        return userRepository.save(existing);
    }

    @Transactional
    public void deleteAccount(Long userId) {
        userRepository.deleteById(userId);
    }

    @Transactional
    public void changePassword(Long userId, String currentPassword, String newPassword) {
        User user = userRepository.findById(userId).orElseThrow();
        if (!passwordEncoder.matches(currentPassword, user.getPassword())) {
            throw new BadCredentialsException("Current password is incorrect");
        }
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
    }

    public List<User> listUsers(Role role) {
        if (role == null) return userRepository.findAll();
        return userRepository.findByRole(role);
    }

    @Transactional
    public void updateRole(Long userId, Role role) {
        User user = userRepository.findById(userId).orElseThrow();
        user.setRole(role);
        userRepository.save(user);
    }

    @Transactional
    public void toggleEnabled(Long userId, boolean enabled) {
        User user = userRepository.findById(userId).orElseThrow();
        user.setEnabled(enabled);
        userRepository.save(user);
    }
    
    public User save(User user) {
        return userRepository.save(user);
    }
    
    public void deleteById(Long id) {
        userRepository.deleteById(id);
    }
    
    public User getCurrentUser(org.springframework.security.core.Authentication authentication) {
        String username = authentication.getName();
        return findByUsername(username).orElseThrow(() -> new RuntimeException("User not found"));
    }
}


