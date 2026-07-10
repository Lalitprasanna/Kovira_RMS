package com.kovira.rms.service;

import com.kovira.rms.model.AppUser;
import org.springframework.stereotype.Service;
import java.util.Collections;
import java.util.List;

@Service // 1. This tells Spring to manage this class as a Bean
public class AddressService {

    // 2. Added the method the CheckoutController is looking for
    public List<?> getAddressesByUser(AppUser user) {
        // For now, returning an empty list so it doesn't crash.
        // Later, you can inject an AddressRepository here to fetch real data!
        return Collections.emptyList();
    }
}