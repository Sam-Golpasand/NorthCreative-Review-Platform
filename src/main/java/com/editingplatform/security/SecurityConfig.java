package com.editingplatform.security;

import jakarta.servlet.DispatcherType;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.JdbcUserDetailsManager;
import org.springframework.security.provisioning.UserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

import javax.sql.DataSource;

@Configuration
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        // Delegating encoder: hashes are stored with a {bcrypt} prefix.
        // Must match the encoder used when users are created (UserServiceImpl).
        return PasswordEncoderFactories.createDelegatingPasswordEncoder();
    }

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
                .requestMatchers(HttpMethod.POST, "/api/user/create").permitAll()
                .requestMatchers("/api/auth/login", "/api/auth/logout").permitAll()
                // This is only for testing. Remove later
                .requestMatchers(HttpMethod.GET, "/api/exportTest").permitAll()
                .requestMatchers(HttpMethod.DELETE, "/api/user/delete/*").hasRole("ADMIN")
                .requestMatchers(HttpMethod.GET, "/api/projects/**").authenticated()
                .anyRequest().authenticated());

        // Session-based auth (JSESSIONID cookie). CSRF is disabled because the SPA
        // talks to the API through the Vite same-origin proxy and the cookie is SameSite=Lax.
        http.csrf(AbstractHttpConfigurer::disable);

        http.formLogin(form -> form
                .loginProcessingUrl("/api/auth/login")
                .successHandler((request, response, authentication) -> {
                    response.setStatus(HttpServletResponse.SC_OK);
                })
                .failureHandler((request, response, exception) -> {
                    response.sendError(HttpServletResponse.SC_UNAUTHORIZED);
                }))
        .logout(logout -> logout
                .logoutUrl("/api/auth/logout")
                .logoutSuccessHandler((request, response, authentication) -> {
                    response.setStatus(HttpServletResponse.SC_NO_CONTENT);
                })
            );

        http.httpBasic(Customizer.withDefaults());
        return http.build();
    }
}
