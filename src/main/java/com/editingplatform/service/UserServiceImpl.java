package com.editingplatform.service;

import com.editingplatform.model.Role;
import com.editingplatform.model.User;
import com.editingplatform.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;

@Service
public class UserServiceImpl implements UserService {

    private final PasswordEncoder encoder = PasswordEncoderFactories.createDelegatingPasswordEncoder();
    private UserRepository userRepository;

    public UserServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User createUser(User user){

        if (user.getPassword() == null || user.getPassword().isBlank())
            throw new IllegalArgumentException("Password is required");
        if (user.getRole() != Role.EDITOR && user.getRole() != Role.CUSTOMER)
            throw new IllegalArgumentException("Role must be EDITOR or CUSTOMER");
        if (user.getEmail().length() < 4) {
            throw new IllegalArgumentException("Email is too short");
        }
        user.setPassword(encoder.encode(user.getPassword()));
        return userRepository.save(user);
    }
}


