package com.kovira.rms.util;

import com.kovira.rms.model.AppUser;
import com.kovira.rms.model.Category;
import com.kovira.rms.repository.CategoryRepository;
import com.kovira.rms.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataLoader implements CommandLineRunner {

    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final PasswordEncoder passwordEncoder;

    public DataLoader(
            UserRepository userRepository,
            CategoryRepository categoryRepository,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.categoryRepository = categoryRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {

        if (userRepository.count() == 0) {

            AppUser admin = new AppUser(
                    "admin",
                    passwordEncoder.encode("admin123"),
                    "ROLE_ADMIN"
            );

            AppUser cashier = new AppUser(
                    "cashier",
                    passwordEncoder.encode("cashier123"),
                    "ROLE_CASHIER"
            );

            userRepository.save(admin);
            userRepository.save(cashier);
        }

        if (categoryRepository.count() == 0) {

            categoryRepository.save(
                    new Category(
                            "Traditional Wear",
                            "Ancient India"
                    )
            );

            categoryRepository.save(
                    new Category(
                            "Royal Collection",
                            "Medieval India"
                    )
            );

            categoryRepository.save(
                    new Category(
                            "Festival Collection",
                            "Cultural Heritage"
                    )
            );

            categoryRepository.save(
                    new Category(
                            "Handloom Collection",
                            "Traditional Crafts"
                    )
            );
        }
    }
}