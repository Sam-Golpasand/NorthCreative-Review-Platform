package com.editingplatform.controller;

import com.editingplatform.EditingplatformApplication;
import com.editingplatform.model.User;
import com.editingplatform.security.CurrentUser;
import com.editingplatform.service.UserService;
import jakarta.websocket.server.PathParam;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import com.editingplatform.service.UserServiceImpl;

import java.util.UUID;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;


@RestController 
@RequestMapping("api/user")
@CrossOrigin(origins = "http://localhost:5173")
public class UserController {

    private final EditingplatformApplication editingplatformApplication;
    private final CurrentUser currentUser;
    private UserService userService;

    public UserController(UserService userService, CurrentUser currentUser, EditingplatformApplication editingplatformApplication) {
        this.userService = userService;
        this.currentUser = currentUser;
        this.editingplatformApplication = editingplatformApplication;
    }


    @PostMapping("/create")
    public ResponseEntity<String> createUser(@RequestBody User user) {
        try {
            userService.createUser(user);
            return ResponseEntity.ok("User created successfully");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // requires an already made session. Idk if its okay to do thsi but we ball

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<String> deleteUser(@PathVariable("id") UUID id) {
        try {
            userService.deleteUser(id);
            return ResponseEntity.ok("User successfully deleted");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    //updates an existing users password
    @PutMapping("/password")
    public ResponseEntity<String> changePassword(@RequestBody User user, Authentication auth) {
        try {
            userService.changePassword(auth.getName(), user.getPassword());
            return ResponseEntity.ok("Password changed");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/get-current")
    public ResponseEntity<User> me() {
        return ResponseEntity.ok(currentUser.getCurrentUser());
    }
    


}