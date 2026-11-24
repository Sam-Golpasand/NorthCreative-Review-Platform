package com.editingplatform.repository;

import com.editingplatform.model.Role;
import com.editingplatform.model.User;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:user_repository_test;DB_CLOSE_DELAY=-1",
        "spring.sql.init.mode=always",
        "spring.jpa.hibernate.ddl-auto=none"
})

@Transactional
class UserRepositoryTest {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EntityManager entityManager;

    private User validUser(String email) {
        User user = new User();
        user.setEmail(email);
        user.setPassword("Password123");
        user.setRole(Role.CUSTOMER);
        return user;
    }

    @Test
    void findByEmailShouldReturnUser() {
        User user = validUser("customer@example.com");
        User savedUser = userRepository.saveAndFlush(user);

        entityManager.clear();

        Optional<User> result = userRepository.findByEmail("customer@example.com");

        assertTrue(result.isPresent());
        assertEquals(savedUser.getId(), result.get().getId());
        assertEquals("customer@example.com", result.get().getEmail());
        assertEquals(Role.CUSTOMER, result.get().getRole());
    }

    @Test
    void findByEmailShouldReturnEmpty() {
        String unknownEmail = "unknown-" + UUID.randomUUID() + "@example.com";
        Optional<User> result = userRepository.findByEmail(unknownEmail);

        assertTrue(result.isEmpty());
    }

    @Test
    void saveShouldRejectDuplicateEmail() {
        String email = "duplicate@example.com";
        userRepository.saveAndFlush(validUser(email));

        assertThrows(DataIntegrityViolationException.class, () ->
                userRepository.saveAndFlush(validUser(email)));
    }

    
}

