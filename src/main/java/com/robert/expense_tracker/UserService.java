package com.robert.expense_tracker;

import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;

@Service  // Marks this as a service-layer component Spring manages
public class UserService {

    private final UserRepository userRepository;

    // Spring automatically passes in the repository (dependency injection)
    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User getUserById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id " + id));
    }

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public User createUser(User user) {
        user.setCreatedAt(LocalDateTime.now());
        return userRepository.save(user);
    }
}