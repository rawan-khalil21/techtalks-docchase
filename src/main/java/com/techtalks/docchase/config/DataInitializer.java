package com.techtalks.docchase.config;

import com.techtalks.docchase.model.Accountant;
import com.techtalks.docchase.repository.AccountantRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner initDefaultAccountant(AccountantRepository repo) {
        return args -> {
            if (repo.count() == 0) {
                BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
                Accountant admin = new Accountant();
                admin.setFullName("Accountant");
                admin.setEmail("admin@docchase.com");
                admin.setPasswordHash(encoder.encode("password"));
                repo.save(admin);
            }
        };
    }
}