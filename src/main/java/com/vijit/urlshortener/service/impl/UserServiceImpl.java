package com.vijit.urlshortener.service.impl;

import com.vijit.urlshortener.dto.CreateUserRequest;
import com.vijit.urlshortener.dto.UserResponse;
import com.vijit.urlshortener.entity.User;
import com.vijit.urlshortener.exception.DuplicateResourceException;
import com.vijit.urlshortener.repository.UserRepository;
import com.vijit.urlshortener.service.UserService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;

    public UserServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    @Transactional
    public UserResponse createUser(CreateUserRequest request) {
        String username = request.username().trim();
        String email = request.email().trim().toLowerCase();

        if (userRepository.existsByUsername(username)) {
            throw new DuplicateResourceException("Username is already in use");
        }
        if (userRepository.existsByEmail(email)) {
            throw new DuplicateResourceException("Email is already in use");
        }

        User user = userRepository.save(new User(username, email));
        return new UserResponse(user.getId(), user.getUsername(), user.getEmail(), user.getCreationTime());
    }
}
