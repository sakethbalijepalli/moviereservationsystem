package com.saketh.moviereservationsystem.config;

import com.saketh.moviereservationsystem.security.JwtAuthFilter;
import com.saketh.moviereservationsystem.security.JwtService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {
    private final JwtService jwtService;
    public SecurityConfig(JwtService jwtService) { this.jwtService = jwtService; }
    @Bean public PasswordEncoder passwordEncoder() { return new BCryptPasswordEncoder(); }
    @Bean public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception { return config.getAuthenticationManager(); }
    @Bean public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        JwtAuthFilter jwtAuthFilter = new JwtAuthFilter(jwtService);
        http.csrf(AbstractHttpConfigurer::disable)
            .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/", "/health", "/auth/**", "/error").permitAll()
                .requestMatchers(HttpMethod.GET, "/movies", "/movies/**", "/genres", "/genres/**", "/showtimes", "/showtimes/**", "/seats", "/seats/**").permitAll()
                .requestMatchers(HttpMethod.POST, "/movies", "/genres", "/showtimes", "/seats").hasAuthority("ADMIN")
                .requestMatchers(HttpMethod.PUT, "/movies/**", "/genres/**", "/showtimes/**", "/seats/**").hasAuthority("ADMIN")
                .requestMatchers(HttpMethod.DELETE, "/movies/**", "/genres/**", "/showtimes/**", "/seats/**").hasAuthority("ADMIN")
                .requestMatchers("/users/me", "/users/me/**").authenticated()
                .requestMatchers(HttpMethod.GET, "/users", "/users/**").hasAuthority("ADMIN")
                .requestMatchers(HttpMethod.PUT, "/users/**").hasAuthority("ADMIN")
                .requestMatchers(HttpMethod.DELETE, "/users/**").hasAuthority("ADMIN")
                .requestMatchers(HttpMethod.GET, "/reservations", "/reservations/**").authenticated()
                .requestMatchers(HttpMethod.POST, "/reservations").authenticated()
                .requestMatchers(HttpMethod.DELETE, "/reservations/**").authenticated()
                .anyRequest().authenticated())
            .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }
}
