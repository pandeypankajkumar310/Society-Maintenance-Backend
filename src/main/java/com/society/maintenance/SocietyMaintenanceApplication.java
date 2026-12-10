package com.society.maintenance;

import com.society.maintenance.model.User;
import com.society.maintenance.repository.UserRepository;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

@SpringBootApplication
public class SocietyMaintenanceApplication {

    public static void main(String[] args) {
        SpringApplication.run(
                SocietyMaintenanceApplication.class,
                args
        );
    }

    @Bean
    BCryptPasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    CommandLineRunner seedAdmin(
            UserRepository userRepository,
            BCryptPasswordEncoder encoder) {

        return args -> {

            if (userRepository
                    .findByEmail("tiwariji@gmail.com")
                    .isEmpty()) {

                User admin = new User();

                admin.setName("Society Administrator");

                admin.setEmail("tiwariji@gmail.com");

                admin.setPhone("9570253423");

                admin.setPassword(
                        encoder.encode("csk@143")
                );

                admin.setRole("ADMIN");

                admin.setStatus("APPROVED");

                userRepository.save(admin);
            }
        };
    }
}