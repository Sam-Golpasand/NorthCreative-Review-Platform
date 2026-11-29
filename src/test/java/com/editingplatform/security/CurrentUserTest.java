package com.editingplatform.security;

import com.editingplatform.model.User;
import com.editingplatform.repository.UserRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

class CurrentUserTest {

    private UserRepository userRepository;
    private CurrentUser currentUser;

    @BeforeEach
    void setUp() {
        // Apart of Spring Security, used for to keep info about auth of current use
        SecurityContextHolder.clearContext();
        userRepository = mock(UserRepository.class);
        currentUser = new CurrentUser(userRepository);
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void idShouldReturnAuthenticatedUserId() {
        String email = "customer@example.com";
        UUID expectedId = UUID.randomUUID();
        User user = mock(User.class);
        when(user.getId()).thenReturn(expectedId);
        when(userRepository.findByEmail(email)).thenReturn(Optional.of(user));

        setAuthenticatedEmail(email);

        UUID actualId = currentUser.id();

        assertEquals(expectedId, actualId);
        verify(userRepository, times(1)).findByEmail(email);
    }

    @Test
    void idShouldRejectMissingAuthentication() {
        ResponseStatusException exception = assertThrows(ResponseStatusException.class,() -> 
        currentUser.id());

        assertEquals(HttpStatus.UNAUTHORIZED, exception.getStatusCode());
        verifyNoInteractions(userRepository);
    }

    @Test
    void idShouldRejectUnknownUser() {
        String email = "unknown@example.com";
        setAuthenticatedEmail(email);
        when(userRepository.findByEmail(email)).thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,() -> 
        currentUser.id());

        assertEquals(HttpStatus.UNAUTHORIZED, exception.getStatusCode());
        verify(userRepository, times(1)).findByEmail(email);
    }

    // Helper function that authenticates emails
    private void setAuthenticatedEmail(String email) {
        var authentication = new UsernamePasswordAuthenticationToken(
                email,
                null,
                List.of(new SimpleGrantedAuthority("ROLE_CUSTOMER"))
        );
        SecurityContextHolder.getContext().setAuthentication(authentication);
    }
}