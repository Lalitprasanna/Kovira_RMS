package com.kovira.rms.controller;

import com.kovira.rms.model.*;
import com.kovira.rms.repository.ProductRepository;
import com.kovira.rms.service.ReviewService;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/reviews")
public class ReviewController {

    private final ReviewService reviewService;
    private final ProductRepository productRepository;

    public ReviewController(
            ReviewService reviewService,
            ProductRepository productRepository) {

        this.reviewService = reviewService;
        this.productRepository = productRepository;
    }

    @PostMapping("/add")
    public String addReview(

            @RequestParam Long productId,

            @RequestParam Integer rating,

            @RequestParam String comment) {

        Product product =
                productRepository
                        .findById(productId)
                        .orElseThrow();

        Review review = new Review();

        review.setProduct(product);

        review.setRating(rating);

        review.setComment(comment);

        reviewService.saveReview(review);

        return "redirect:/buyer/product/"
                + productId;
    }
}