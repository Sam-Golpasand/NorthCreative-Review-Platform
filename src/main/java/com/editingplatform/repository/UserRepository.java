package com.editingplatform.repository;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import com.editingplatform.model.User;

@Repository 
public class UserRepository {

    private final JdbcTemplate jdbcTemplate;
    
    public UserRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }
    
    public void save(User user) {
        
        String sql = "INSERT INTO users VALUES (?, ?)";

        jdbcTemplate.update(sql,
            user.getName(),
            user.getRole());
        
    }
    
}