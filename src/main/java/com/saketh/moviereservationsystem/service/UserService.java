package com.saketh.moviereservationsystem.service;

import com.saketh.moviereservationsystem.dto.UserResponse;
import com.saketh.moviereservationsystem.entity.Role;
import com.saketh.moviereservationsystem.entity.User;
import com.saketh.moviereservationsystem.exception.UserNotFoundException;
import com.saketh.moviereservationsystem.repository.UserRepository;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public UserResponse promoteToAdmin(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found for the given id " + userId));

        user.setRole(Role.ADMIN);
        User savedUser = userRepository.save(user);
        return new UserResponse(savedUser.getId(),savedUser.getEmail(),savedUser.getRole());
    }
}