package com.kovira.rms.controller;

import com.kovira.rms.dto.SaleRequest;
import com.kovira.rms.repository.SaleRepository; // Added import
import com.kovira.rms.service.ProductService;
import com.kovira.rms.service.SaleService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/sales")
public class SaleController {

    private final ProductService productService;
    private final SaleService saleService;
    private final SaleRepository saleRepository; // Added repository dependency

    // Updated Constructor to support the dependency injection
    public SaleController(
            ProductService productService,
            SaleService saleService,
            SaleRepository saleRepository) {

        this.productService = productService;
        this.saleService = saleService;
        this.saleRepository = saleRepository;
    }

    // NEW ENDPOINT: Admin Sales Levels Dashboard
    @GetMapping("/dashboard")
    public String adminSalesDashboard(Model model) {
        // Fetch the aggregated sales metric report
        List<Map<String, Object>> report = saleRepository.getSalesPerformanceReport();
        
        // Pass it along to the Thymeleaf model context
        model.addAttribute("salesReport", report);
        
        return "admin-sales-dashboard"; // Maps to templates/admin-sales-dashboard.html
    }

    @GetMapping("/new")
    public String saleForm(Model model) {
        model.addAttribute("products", productService.getAllProducts());
        model.addAttribute("saleRequest", new SaleRequest());
        return "sale-form";
    }

    @PostMapping("/process")
    public String processSale(@ModelAttribute SaleRequest saleRequest, Model model) {
        try {
            // Run standard inventory deduction and potential automatic email alert triggers
            saleService.processSale(
                    saleRequest.getProductId(),
                    saleRequest.getQuantity()
            );
            return "redirect:/inventory";
            
        } catch (RuntimeException e) {
            // Catch insufficient stock or item parameters missing exceptions safely
            model.addAttribute("errorMessage", e.getMessage());
            
            // Reload your drop-down choices so the user doesn't see blank selectors
            model.addAttribute("products", productService.getAllProducts());
            model.addAttribute("saleRequest", saleRequest);
            
            return "sale-form"; // Return right back to the form with the error shown!
        }
    }
}