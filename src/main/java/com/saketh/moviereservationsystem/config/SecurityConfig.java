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
 public SecurityConfig(JwtService jwtService){this.jwtService=jwtService;}
 @Bean public PasswordEncoder passwordEncoder(){return new BCryptPasswordEncoder();}
 @Bean public AuthenticationManager authenticationManager(AuthenticationConfiguration c)throws Exception{return c.getAuthenticationManager();}
 @Bean public SecurityFilterChain securityFilterChain(HttpSecurity http)throws Exception{
  http.csrf(AbstractHttpConfigurer::disable).sessionManagement(s->s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
  .authorizeHttpRequests(auth->auth
   .requestMatchers("/","/health","/auth/**","/error").permitAll()
   .requestMatchers(HttpMethod.GET,"/movies","/movies/**","/genres","/genres/**","/showtimes","/showtimes/**","/seats","/seats/**","/screens","/screens/**").permitAll()
   .requestMatchers(HttpMethod.POST,"/movies","/genres","/showtimes","/seats","/screens").hasAnyAuthority("ADMIN","ROLE_ADMIN")
   .requestMatchers(HttpMethod.PUT,"/movies/**","/genres/**","/showtimes/**","/seats/**","/screens/**").hasAnyAuthority("ADMIN","ROLE_ADMIN")
   .requestMatchers(HttpMethod.DELETE,"/movies/**","/genres/**","/showtimes/**","/seats/**","/screens/**").hasAnyAuthority("ADMIN","ROLE_ADMIN")
   .requestMatchers("/users/me","/users/me/**").authenticated()
   .requestMatchers(HttpMethod.GET,"/users","/users/**").hasAnyAuthority("ADMIN","ROLE_ADMIN")
   .requestMatchers(HttpMethod.PUT,"/users/**").hasAnyAuthority("ADMIN","ROLE_ADMIN")
   .requestMatchers(HttpMethod.DELETE,"/users/**").hasAnyAuthority("ADMIN","ROLE_ADMIN")
   .requestMatchers(HttpMethod.GET,"/reservations/available-seats/**").permitAll()
   .requestMatchers("/reservations","/reservations/**").authenticated()
   .anyRequest().authenticated())
  .addFilterBefore(new JwtAuthFilter(jwtService),UsernamePasswordAuthenticationFilter.class);
  return http.build();}
}
