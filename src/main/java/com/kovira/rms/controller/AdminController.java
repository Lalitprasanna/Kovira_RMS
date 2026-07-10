package com.kovira.rms.controller;

import com.kovira.rms.model.Category;
import com.kovira.rms.model.Order;
import com.kovira.rms.model.Product;
import com.kovira.rms.repository.OrderRepository;
import com.kovira.rms.service.CategoryService;
import com.kovira.rms.service.ProductService;

import jakarta.validation.Valid;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final ProductService productService;
    private final CategoryService categoryService;
    private final OrderRepository orderRepository;

    public AdminController(
            ProductService productService,
            CategoryService categoryService,
            OrderRepository orderRepository) {

        this.productService = productService;
        this.categoryService = categoryService;
        this.orderRepository = orderRepository;
    }

    // ==========================
    // VIEW ALL PRODUCTS
    // ==========================

    @GetMapping("/products")
    public String adminProducts(Model model) {

        model.addAttribute(
                "products",
                productService.getAllProducts());

        return "inventory";
    }

    // ==========================
    // ADD PRODUCT PAGE
    // ==========================

    @GetMapping("/add-product")
    public String addProductForm(Model model) {

        model.addAttribute(
                "product",
                new Product());

        model.addAttribute(
                "categories",
                categoryService.getAllCategories());

        return "add-product";
    }

    // ==========================
    // SAVE PRODUCT
    // ==========================

    @PostMapping("/save-product")
    public String saveProduct(

            @Valid
            @ModelAttribute("product")
            Product product,

            BindingResult result,

            @RequestParam("categoryId")
            Long categoryId,

            Model model) {

        if (result.hasErrors()) {

            model.addAttribute(
                    "categories",
                    categoryService.getAllCategories());

            return "add-product";
        }

        productService.saveProduct(
                product,
                categoryId);

        return "redirect:/inventory";
    }

    // ==========================
    // EDIT PRODUCT
    // ==========================

    @GetMapping("/edit-product/{id}")
    public String editProduct(
            @PathVariable Long id,
            Model model) {

        Product product =
                productService.getProductById(id);

        model.addAttribute(
                "product",
                product);

        model.addAttribute(
                "categories",
                categoryService.getAllCategories());

        return "edit-product";
    }

    // ==========================
    // UPDATE PRODUCT
    // ==========================

    @PostMapping("/update-product")
    public String updateProduct(

            @Valid
            @ModelAttribute("product")
            Product product,

            BindingResult result,

            @RequestParam("categoryId")
            Long categoryId,

            Model model) {

        if (result.hasErrors()) {

            model.addAttribute(
                    "categories",
                    categoryService.getAllCategories());

            return "edit-product";
        }

        Category category =
                categoryService.getCategoryById(categoryId);

        product.setCategory(category);

        productService.updateProduct(product);

        return "redirect:/inventory";
    }

    // ==========================
    // DELETE PRODUCT
    // ==========================

    @GetMapping("/delete-product/{id}")
    public String deleteProduct(
            @PathVariable Long id) {

        productService.deleteProduct(id);

        return "redirect:/inventory";
    }

    // ==========================
    // VIEW ALL ORDERS
    // ==========================

    @GetMapping("/orders")
    public String viewOrders(Model model) {

        model.addAttribute(
                "orders",
                orderRepository.findAll());

        return "admin-orders";
    }

    // ==========================
    // UPDATE ORDER STATUS
    // ==========================

    @GetMapping("/order-status/{id}/{status}")
    public String updateOrderStatus(
            @PathVariable Long id,
            @PathVariable String status) {

        Order order =
                orderRepository.findById(id)
                        .orElseThrow();

        order.setStatus(status);

        orderRepository.save(order);

        return "redirect:/admin/orders";
    }
}