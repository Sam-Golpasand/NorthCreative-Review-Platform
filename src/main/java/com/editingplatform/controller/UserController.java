package com.editingplatform.controller;

import com.editingplatform.model.User;
import com.editingplatform.security.CurrentUser;
import com.editingplatform.service.UserService;
import jakarta.websocket.server.PathParam;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import com.editingplatform.service.UserServiceImpl;

import java.util.UUID;

@RestController 
@RequestMapping("api/user")
@CrossOrigin(origins = "http://localhost:5173")
public class UserController {

    private UserService userService;
    private final CurrentUser currentUser;

    public UserController(UserService userService, CurrentUser currentUser) {
        this.userService = userService;
        this.currentUser = currentUser;
    }


    @PostMapping("/create")
    public ResponseEntity<String> createUser(@RequestBody User user) {
        try {

            userService.createUser(user);
            return ResponseEntity.ok("User created successfully");
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // requires an already made session. Idk if its okay to do thsi but we ball
    @GetMapping("/me")
    public ResponseEntity<User> me() {
        return ResponseEntity.ok(currentUser.user());
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<String> deleteUser(@PathVariable("id") UUID id) {
        try {
            userService.deleteUser(id);
            return ResponseEntity.ok("User successfully deleted");
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    //updates an existing users password
    @PutMapping("/password")
    public ResponseEntity<String> changePassword(@RequestBody User user, Authentication auth) {
        userService.changePassword(auth.getName(), user.getPassword());
        return ResponseEntity.ok("Password changed");
    }


}