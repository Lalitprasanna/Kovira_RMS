package com.kovira.rms.repository;

import com.kovira.rms.model.Order;
import com.kovira.rms.model.AppUser;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface OrderRepository extends JpaRepository<Order, Long> {
    // Finds only the orders that belong to the logged-in buyer
    List<Order> findByBuyer(AppUser buyer);
}