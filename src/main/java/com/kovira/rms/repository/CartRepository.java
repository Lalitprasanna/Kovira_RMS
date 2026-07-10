package com.kovira.rms.repository;

import com.kovira.rms.model.Cart;
import com.kovira.rms.model.AppUser;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface CartRepository extends JpaRepository<Cart, Long> {
    // Fetches the specific cart owned by this user
    Optional<Cart> findByBuyer(AppUser buyer);
}