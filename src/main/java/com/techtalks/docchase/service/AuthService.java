
package com.techtalks.docchase.service;

import com.techtalks.docchase.model.Accountant;
import com.techtalks.docchase.repository.AccountantRepository;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final AccountantRepository accountantRepository;
    private final BCryptPasswordEncoder passwordEncoder;

    public AuthService(AccountantRepository accountantRepository) {
        this.accountantRepository = accountantRepository;
        this.passwordEncoder = new BCryptPasswordEncoder();
    }

    public boolean login(String email, String password) {

        if (email == null || password == null) {
            return false;
        }

        return accountantRepository.findByEmail(email.trim())
                .map(accountant -> passwordEncoder.matches(
                        password,
                        accountant.getPasswordHash()
                ))
                .orElse(false);
    }
}
