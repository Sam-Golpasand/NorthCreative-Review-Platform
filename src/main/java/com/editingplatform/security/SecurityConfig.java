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


    // All new endpoints require permission here.
    // If you see any missing, please add them
    // Remember to check for project membership in the service layer if necessary
    // Broad rules (e.g. /**) must go last, since the first match wins
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http.authorizeHttpRequests(auth -> auth
                .dispatcherTypeMatchers(DispatcherType.FORWARD, DispatcherType.ERROR).permitAll()

                // public
                .requestMatchers(HttpMethod.GET, "/api/").permitAll()
                .requestMatchers(HttpMethod.POST, "/api/user/create").permitAll()
                .requestMatchers("/api/auth/login", "/api/auth/logout").permitAll()

                // users
                .requestMatchers(HttpMethod.PUT, "/api/user/password").authenticated()
                .requestMatchers(HttpMethod.DELETE, "/api/user/delete/*").hasRole("ADMIN")

                // This is only for testing. Remove later
                .requestMatchers("/h2-console/**").permitAll()
                
                // Exports
                .requestMatchers(HttpMethod.GET, "/api/projects/*/versions/*/markers/download").hasRole("EDITOR")
                // Imports
                .requestMatchers(HttpMethod.POST, "/api/projects/*/versions/*/markers/import").hasRole("EDITOR")
                // Submit drafts
                .requestMatchers(HttpMethod.POST, "/api/projects/*/versions/*/notes/submit").authenticated()

                // Projects
                .requestMatchers(HttpMethod.POST, "/api/projects").hasRole("EDITOR")
                .requestMatchers(HttpMethod.POST, "/api/projects/*/versions").hasRole("EDITOR")
                .requestMatchers(HttpMethod.DELETE, "/api/projects/*").hasRole("EDITOR")
                .requestMatchers(HttpMethod.GET, "/api/projects").authenticated()
                .requestMatchers(HttpMethod.GET, "/api/projects/**").authenticated()
                .requestMatchers(HttpMethod.POST, "/api/projects/*/versions/*/notes").authenticated()
                .requestMatchers(HttpMethod.DELETE, "/api/projects/*/versions/*/notes/*").authenticated()
                .requestMatchers(HttpMethod.POST, "/api/projects/*/versions/*/notes/*/publish").authenticated()
                .requestMatchers(HttpMethod.POST, "/api/projects/*/versions/*/notes/submit").authenticated()

                // Invites
                .requestMatchers(HttpMethod.POST, "/api/invite_links/create").authenticated()
                .requestMatchers(HttpMethod.POST, "/api/invite_links/*/accept").authenticated()
                .requestMatchers(HttpMethod.GET, "/api/invite_links/*").authenticated()
                .requestMatchers(HttpMethod.GET, "/api/invite_links/*/isValid").authenticated()
                .requestMatchers(HttpMethod.DELETE, "/api/invite_links/*/delete").authenticated()

                .requestMatchers(HttpMethod.GET, "/api/user/get-current").authenticated()

                // Any endpoint not listed above will be denied by default
                .anyRequest().denyAll());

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

        // for h2 tests only
        http.headers(h -> h.frameOptions(f -> f.sameOrigin()));

        http.httpBasic(Customizer.withDefaults());
        return http.build();
    }
}