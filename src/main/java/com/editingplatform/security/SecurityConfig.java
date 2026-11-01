package com.editingplatform.security;

import jakarta.servlet.DispatcherType;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.provisioning.JdbcUserDetailsManager;
import org.springframework.security.provisioning.UserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

import javax.sql.DataSource;

@Configuration
public class SecurityConfig {

    @Bean
    public UserDetailsManager userDetailsManager(DataSource dataSource) {
        JdbcUserDetailsManager manager = new JdbcUserDetailsManager(dataSource);

        // define query to retrieve user by username
        manager.setUsersByUsernameQuery(
                "SELECT email, password_hash, true FROM users WHERE email=?");

        // define query to retrieve roles by username
        manager.setAuthoritiesByUsernameQuery(
                "SELECT email, CONCAT('ROLE_', role) FROM users WHERE email=?");
        return manager;
    }


    // Alle permissions skal hardcodes her
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http.authorizeHttpRequests(c -> c
                .dispatcherTypeMatchers(DispatcherType.FORWARD, DispatcherType.ERROR).permitAll()
                .requestMatchers(HttpMethod.POST, "/api/user").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/").permitAll()
                // Role rules here, could be, depending on endpoints:
                //.requestMatchers(HttpMethod.POST, "/api/projects").hasRole("EDITOR")
                //.requestMatchers(HttpMethod.POST, "/api/projects/*/versions").hasRole("EDITOR")
                //.requestMatchers(HttpMethod.POST, "/api/projects/*/notes").hasRole("CUSTOMER")
                .requestMatchers(HttpMethod.GET, "/api/projects", "/api/projects/**").authenticated()
                .anyRequest().denyAll());
        http.httpBasic(Customizer.withDefaults());
        http.csrf(csrf -> csrf.disable());
        return http.build();
    }
}
