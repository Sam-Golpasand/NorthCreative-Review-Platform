package com.editingplatform.service;

import com.editingplatform.model.Role;
import com.editingplatform.model.User;
import com.editingplatform.repository.UserRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class UserServiceImplTest {

    private UserRepository userRepository;
    private UserServiceImpl userService;
    private PasswordEncoder passwordEncoder;

    @BeforeEach
    void setUp() {
        userRepository = mock(UserRepository.class);
        userService = new UserServiceImpl(userRepository);

        passwordEncoder =
                PasswordEncoderFactories.createDelegatingPasswordEncoder();
    }

    private User createValidUser() {
        User user = new User();
        user.setEmail("test@example.com");
        user.setPassword("testPassword123");
        user.setRole(Role.EDITOR);
        return user;
    }

    @Test
    void createUserAcceptsEditorRole() {
        User user = createValidUser();

        when(userRepository.save(user)).thenReturn(user);

        User result = userService.createUser(user);

        assertSame(user, result);
        assertEquals(Role.EDITOR, result.getRole());

        verify(userRepository).save(user);
    }

    @Test
    void createUserAcceptsCustomerRole() {
        User user = createValidUser();
        user.setRole(Role.CUSTOMER);

        when(userRepository.save(user)).thenReturn(user);

        User result = userService.createUser(user);

        assertSame(user, result);
        assertEquals(Role.CUSTOMER, result.getRole());

        verify(userRepository).save(user);
    }

    @Test
    void createUserRejectsNullPassword() {
        User user = createValidUser();
        user.setPassword(null);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> userService.createUser(user)
        );

        assertEquals("Password is required",
                exception.getMessage());

        verifyNoInteractions(userRepository);
    }

    @Test
    void createUserRejectsBlankPassword() {
        User user = createValidUser();
        user.setPassword("   ");

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> userService.createUser(user)
        );

        assertEquals("Password is required",
                exception.getMessage());

        verifyNoInteractions(userRepository);
    }

    @Test
    void createUserRejectsAdminRole() {
        User user = createValidUser();
        user.setRole(Role.ADMIN);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> userService.createUser(user)
        );

        assertEquals("Role must be EDITOR or CUSTOMER",
                exception.getMessage());

        verifyNoInteractions(userRepository);
    }

    @Test
    void createUserRejectsShortEmail() {
        User user = createValidUser();
        user.setEmail("abc");

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> userService.createUser(user)
        );

        assertEquals("Email is too short",
                exception.getMessage());

        verifyNoInteractions(userRepository);
    }

    @Test
    void createUserHashesPasswordBeforeSaving() {
        User user = createValidUser();
        String originalPassword = user.getPassword();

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
    void deleteUserRemovesExistingUser() {
        UUID userId = UUID.randomUUID();

        when(userRepository.existsById(userId))
                .thenReturn(true);

        userService.deleteUser(userId);

        verify(userRepository).existsById(userId);
        verify(userRepository).deleteById(userId);
    }

    @Test
    void deleteUserRejectsNonexistentUser() {
        UUID userId = UUID.randomUUID();

        when(userRepository.existsById(userId))
                .thenReturn(false);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> userService.deleteUser(userId)
        );

        assertEquals("User not found",
                exception.getMessage());

        verify(userRepository, never()).deleteById(userId);
    }

    @Test
    void changePasswordHashesAndSavesNewPassword() {
        User user = createValidUser();
        String email = user.getEmail();
        String newPassword = "newPassword456";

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
