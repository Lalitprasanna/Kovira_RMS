package com.kovira.rms.controller;

import com.kovira.rms.model.Product;
import com.kovira.rms.security.CustomUserDetails;
import com.kovira.rms.service.ProductService;
import com.kovira.rms.service.ReviewService;
import com.kovira.rms.repository.OrderRepository;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/buyer")
public class BuyerController {

    private final ProductService productService;
    private final OrderRepository orderRepository;
    private final ReviewService reviewService;

    public BuyerController(
            ProductService productService,
            OrderRepository orderRepository,
            ReviewService reviewService) {

        this.productService = productService;
        this.orderRepository = orderRepository;
        this.reviewService = reviewService;
    }

    // Buyer Home Page
    @GetMapping("/products")
    public String viewProducts(
            @RequestParam(required = false) String keyword,
            Model model) {

        if (keyword != null && !keyword.isEmpty()) {
            model.addAttribute("products", productService.searchProducts(keyword));
        } else {
            model.addAttribute("products", productService.getAllProducts());
        }

        return "buyer-products";
    }

    // Product Details Page
    @GetMapping("/product/{id}")
    public String productDetails(
            @PathVariable Long id,
            Model model) {

        Product product = productService.getProductById(id);

        model.addAttribute("product", product);
        model.addAttribute("reviews", reviewService.getReviews(product));

        return "product-details";
    }

    // SECURED: Only fetches orders that belong to the logged-in buyer context
    @GetMapping("/orders")
    public String myOrders(@AuthenticationPrincipal CustomUserDetails currentUser, Model model) {
        model.addAttribute("orders", orderRepository.findByBuyer(currentUser.getAppUser()));
        return "orders";
    }
}