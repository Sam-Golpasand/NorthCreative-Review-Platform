    package com.editingplatform.service;

import com.editingplatform.model.Role;
import com.editingplatform.model.User;
import com.editingplatform.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.UUID;
import java.util.NoSuchElementException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class UserServiceImplTest {

    private UserRepository userRepository;
    private UserServiceImpl userService;

    @BeforeEach
    void setUp() {
        userRepository = mock(UserRepository.class);
        userService = new UserServiceImpl(userRepository);
    }

    private User validUser(Role role) {
        User user = new User();
        user.setEmail("test@gmail.com");
        user.setPassword("Password123");
        user.setRole(role);
        return user;
    }

    @Test
    void createUserShouldRejectInvalidEmail() {
        User user = validUser(Role.CUSTOMER);
        user.setEmail("invalidemail");

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,() -> 
                userService.createUser(user));

        assertEquals("Invalid email address", exception.getMessage());
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void createUserShouldRejectNullEmail() {
        User user = validUser(Role.CUSTOMER);
        user.setEmail(null);

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,() -> 
        userService.createUser(user));

        assertEquals("Invalid email address", exception.getMessage());
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void createUserShouldRejectNullPassword() {
        User user = validUser(Role.CUSTOMER);
        user.setPassword(null);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,() -> 
                userService.createUser(user));

        assertEquals("Password is required", exception.getMessage());
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void createUserShouldRejectBlankPassword() {
        User user = validUser(Role.CUSTOMER);
        user.setPassword("   ");

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class, () -> 
                userService.createUser(user));
                
        assertEquals("Password is required", exception.getMessage());
        verify(userRepository, never()).save(any(User.class));
    }
    
    @Test
    void createUserShouldRejectAdminRole() {
        User user = validUser(Role.ADMIN);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,() -> 
                userService.createUser(user));

        assertEquals("Role must be EDITOR or CUSTOMER", exception.getMessage());
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void createUserShouldRejectNullRole() {
        User user = validUser(null);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,() ->
                 userService.createUser(user));

        assertEquals("Role must be EDITOR or CUSTOMER", exception.getMessage());
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void createUserShouldCreateValidCustomer() {
        // Create a valid user with the CUSTOMER role
        User user = validUser(Role.CUSTOMER);

        // Mock the repository to return the same user when saved
        when(userRepository.save(user)).thenReturn(user);

        // Call the service method to create the user
        User createdUser = userService.createUser(user);

        // Verify that the returned user is the same object
        assertSame(user, createdUser);

        // Verify that the user has the correct role
        assertEquals(Role.CUSTOMER, createdUser.getRole());

        // Verify that save() was called exactly once with this user
        verify(userRepository, times(1)).save(user);
    }

    @Test
    void createUserShouldCreateValidEditor() {
        User user = validUser(Role.EDITOR);
        when(userRepository.save(user)).thenReturn(user);

        User createdUser = userService.createUser(user);

        assertSame(user, createdUser);
        assertEquals(Role.EDITOR, createdUser.getRole());
        verify(userRepository, times(1)).save(user);
    }

    @Test
    void deleteUserShouldDeleteExistingUser() {
        UUID userId = UUID.randomUUID();
        when(userRepository.existsById(userId)).thenReturn(true);

        userService.deleteUser(userId);

        verify(userRepository, times(1)).existsById(userId);
        verify(userRepository, times(1)).deleteById(userId);
    }

    @Test
    void deleteUserShouldRejectNonExistingUser() {
        UUID userId = UUID.randomUUID();

        // Makes so user does not exist mock db
        when(userRepository.existsById(userId)).thenReturn(false);

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> 
        userService.deleteUser(userId));

        assertEquals("User not found", exception.getMessage());
        verify(userRepository, never()).deleteById(any(UUID.class));
    }


    @Test
    void createUserHashesPasswordBeforeSaving() {
        User user = validUser(Role.EDITOR);
        String originalPassword = user.getPassword();

        PasswordEncoder passwordEncoder =
                PasswordEncoderFactories.createDelegatingPasswordEncoder();

        when(userRepository.save(user)).thenAnswer(invocation -> {
            User savedUser = invocation.getArgument(0);

            assertNotEquals(originalPassword,
                    savedUser.getPassword());

            assertTrue(passwordEncoder.matches(
                    originalPassword,
                    savedUser.getPassword()));

            return savedUser;
        });

        userService.createUser(user);

        verify(userRepository).save(user);
    }

    @Test
    void changePasswordHashesAndSavesNewPassword() {
        User user = validUser(Role.EDITOR);
        String email = user.getEmail();
        String newPassword = "newPassword456";

        PasswordEncoder passwordEncoder =
                PasswordEncoderFactories.createDelegatingPasswordEncoder();

        user.setPassword(passwordEncoder.encode(
                user.getPassword()));

        String oldPasswordHash = user.getPassword();

        when(userRepository.findByEmail(email))
                .thenReturn(Optional.of(user));

        when(userRepository.save(user)).thenAnswer(invocation -> {
            User savedUser = invocation.getArgument(0);

            assertNotEquals(newPassword,
                    savedUser.getPassword());

            assertNotEquals(oldPasswordHash,
                    savedUser.getPassword());

            assertTrue(passwordEncoder.matches(
                    newPassword,
                    savedUser.getPassword()));

            return savedUser;
        });

        userService.changePassword(email, newPassword);

        verify(userRepository).findByEmail(email);
        verify(userRepository).save(user);
    }

    @Test
    void changePasswordRejectsNonexistentUser() {
        String email = "missing@example.com";

        when(userRepository.findByEmail(email))
                .thenReturn(Optional.empty());

        assertThrows(
                NoSuchElementException.class,
                () -> userService.changePassword(
                        email, "newPassword456")
        );

        verify(userRepository, never()).save(any(User.class));
    }

}
