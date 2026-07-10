package com.kovira.rms.repository;

import com.kovira.rms.model.Product;
import com.kovira.rms.model.Review;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ReviewRepository
        extends JpaRepository<Review, Long> {

    List<Review> findByProduct(Product product);
}