package com.kovira.rms.service;

import com.kovira.rms.model.AppUser;
import com.kovira.rms.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public void registerBuyer(AppUser user) {

        user.setPassword(
                passwordEncoder.encode(
                        user.getPassword()));

        user.setRole("ROLE_BUYER");

        userRepository.save(user);
    }
}