package com.vijit.urlshortener.service;

import com.vijit.urlshortener.dto.CreateUserRequest;
import com.vijit.urlshortener.dto.UserResponse;

public interface UserService {
    UserResponse createUser(CreateUserRequest request);
}
