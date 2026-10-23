package com.editingplatform.service;

import org.springframework.stereotype.Service;

import com.editingplatform.model.User;
import com.editingplatform.repository.UserRepository;

@Service 
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public void createUser(User user) {

        if (user.getName().length() > 4) {
            throw new IllegalArgumentException("Name too short");
        }
        
        userRepository.save(user);
    }

    
}