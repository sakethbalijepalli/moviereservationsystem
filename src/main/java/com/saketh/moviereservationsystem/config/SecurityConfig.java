package com.saketh.moviereservationsystem.config;

import com.saketh.moviereservationsystem.security.JwtAuthFilter;
import com.saketh.moviereservationsystem.security.JwtService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    private final JwtService jwtService;

    public SecurityConfig(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        http.csrf(AbstractHttpConfigurer::disable);
        http.sessionManagement(session ->
                session.sessionCreationPolicy(SessionCreationPolicy.STATELESS));

        http.authorizeHttpRequests(auth -> auth
                .requestMatchers("/auth/**").permitAll()

                // Genres — browsing open to everyone, creating restricted
                .requestMatchers(HttpMethod.GET, "/genres").permitAll()
                .requestMatchers(HttpMethod.POST, "/genres").hasRole("ADMIN")

                // Movies — browsing open to everyone, mutating restricted
                .requestMatchers(HttpMethod.GET, "/movies/**").permitAll()
                .requestMatchers(HttpMethod.POST, "/movies").hasRole("ADMIN")
                .requestMatchers(HttpMethod.DELETE, "/movies/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.PUT, "/movies/**").hasRole("ADMIN")

                // Screens — treated as internal/operational, ADMIN-only for everything
                .requestMatchers("/screens/**").hasRole("ADMIN")

                // Showtimes — browsing open to everyone, mutating restricted
                .requestMatchers(HttpMethod.GET, "/showtimes/**").permitAll()
                .requestMatchers(HttpMethod.POST, "/showtimes").hasRole("ADMIN")
                .requestMatchers(HttpMethod.DELETE, "/showtimes/**").hasRole("ADMIN")

                .requestMatchers("/admin/reports/**").hasRole("ADMIN")

                .anyRequest().authenticated()
        );

        http.addFilterBefore(new JwtAuthFilter(jwtService), UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }
}