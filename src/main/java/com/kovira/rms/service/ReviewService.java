package com.kovira.rms.service;

import com.kovira.rms.model.*;
import com.kovira.rms.repository.*;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ReviewService {

    private final ReviewRepository reviewRepository;

    public ReviewService(
            ReviewRepository reviewRepository) {

        this.reviewRepository = reviewRepository;
    }

    public Review saveReview(
            Review review) {

        return reviewRepository.save(review);
    }

    public List<Review> getReviews(
            Product product) {

        return reviewRepository
                .findByProduct(product);
    }
}