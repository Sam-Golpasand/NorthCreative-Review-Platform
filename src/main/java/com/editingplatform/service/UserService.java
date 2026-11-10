package com.editingplatform.service;

import com.editingplatform.model.User;

import java.util.UUID;

public interface UserService {
    User createUser(User user);
    void deleteUser(UUID id);
    void changePassword(String email, String newPassword);

}
