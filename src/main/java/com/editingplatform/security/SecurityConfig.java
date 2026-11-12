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
                .requestMatchers("/h2-console/**").permitAll()
                .requestMatchers(HttpMethod.POST, "/api/user/create").permitAll()
                .requestMatchers(HttpMethod.PUT, "/api/user/password").permitAll()
                .requestMatchers(HttpMethod.DELETE, "/api/user/delete/*").hasRole("ADMIN")
                // This is only for testing. Remove later
                .requestMatchers(HttpMethod.GET, "/api/exportTest").permitAll()
                .requestMatchers(HttpMethod.POST, "/api/projects/*/videos").permitAll()

                .requestMatchers(HttpMethod.GET,"/api/projects/**").authenticated()
                .anyRequest().authenticated());
        http.httpBasic(Customizer.withDefaults());
        // for h2 tests only
        http.headers(h -> h.frameOptions(f -> f.sameOrigin()));
        http.csrf(csrf -> csrf.disable());
        return http.build();
    }
}
