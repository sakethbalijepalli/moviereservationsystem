package com.saketh.moviereservationsystem.bootstrap;

import com.saketh.moviereservationsystem.entity.Role;
import com.saketh.moviereservationsystem.entity.User;
import com.saketh.moviereservationsystem.exception.UserNotFoundException;
import com.saketh.moviereservationsystem.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class AdminSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final String seedAdminEmail;
    private final String seedAdminPassword;

    public AdminSeeder(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            @Value("${admin.seed.email}") String seedAdminEmail,
            @Value("${admin.seed.password}") String seedAdminPassword) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.seedAdminEmail = seedAdminEmail;
        this.seedAdminPassword = seedAdminPassword;
    }

    @Override
    public void run(String... args) {
        Optional<User> user = userRepository.findByEmail(seedAdminEmail);

        if(user.isPresent()){
            User existingUser = user.get();
            if(!existingUser.getRole().equals(Role.ADMIN)){
                existingUser.setRole(Role.ADMIN);
                userRepository.save(existingUser);
                System.out.println("User upgraded to admin for the given email " + seedAdminEmail);
            }
        }else{
            User newAdminUser = new User();
            newAdminUser.setEmail(seedAdminEmail);
            newAdminUser.setRole(Role.ADMIN);
            newAdminUser.setPasswordHash(passwordEncoder.encode(seedAdminPassword));
            userRepository.save(newAdminUser);
            System.out.println("Admin user created for the given email " + seedAdminEmail);
        }
    }
}