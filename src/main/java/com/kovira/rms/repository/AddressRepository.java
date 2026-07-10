package com.kovira.rms.repository;

import com.kovira.rms.model.Address;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface AddressRepository extends JpaRepository<Address, Long> {
    // Corrected to map directly to the model's 'buyer' property mapping field
    List<Address> findByBuyerId(Long buyerId);
}