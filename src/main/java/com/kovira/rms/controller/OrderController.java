package com.kovira.rms.controller;

import com.kovira.rms.model.*;
import com.kovira.rms.repository.*;
import com.kovira.rms.security.CustomUserDetails; 
import com.kovira.rms.service.OrderService;
import com.kovira.rms.service.PdfService;
import com.kovira.rms.service.SaleService;
import org.springframework.http.MediaType;
import java.io.ByteArrayInputStream;
import org.springframework.http.HttpHeaders;

import org.springframework.core.io.InputStreamResource;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@Controller
@RequestMapping("/orders")
public class OrderController {

    private final CartRepository cartRepository;
    private final AddressRepository addressRepository;
    private final OrderService orderService;
    private final PdfService pdfService;
    private final OrderRepository orderRepository;
    private final SaleService saleService;

    public OrderController(
            CartRepository cartRepository,
            AddressRepository addressRepository,
            OrderService orderService,
            OrderRepository orderRepository,
            PdfService pdfService,
            SaleService saleService) {

        this.cartRepository = cartRepository;
        this.addressRepository = addressRepository;
        this.orderService = orderService;
        this.orderRepository = orderRepository;
        this.pdfService = pdfService;
        this.saleService = saleService; 
    }

    @GetMapping("/all-orders")
    public String viewAllOrders(
            @AuthenticationPrincipal CustomUserDetails currentUser, 
            Model model) {
            
        String role = currentUser.getAppUser().getRole();
        if (!"ROLE_ADMIN".equals(role) && !"ROLE_CASHIER".equals(role)) {
            return "redirect:/error";
        }

        List<Order> allOrders = orderRepository.findAll();
        model.addAttribute("orders", allOrders);
        
        return "admin-orders"; 
    }

    @GetMapping("/checkout/{cartId}")
    public String checkoutPage(
            @PathVariable Long cartId,
            @AuthenticationPrincipal CustomUserDetails currentUser, 
            Model model) {

        Cart cart = cartRepository.findById(cartId)
                .orElseThrow(() -> new RuntimeException("Cart Not Found"));

        if (cart.getBuyer() == null || !cart.getBuyer().getId().equals(currentUser.getAppUser().getId())) {
            return "redirect:/error"; 
        }

        model.addAttribute("cart", cart);
        model.addAttribute("addresses", addressRepository.findByBuyerId(currentUser.getAppUser().getId()));

        return "checkout";
    }

    @PostMapping("/place-order")
    public String placeOrder(
            @RequestParam Long cartId,
            @RequestParam String fullName,
            @RequestParam String street,
            @RequestParam String city,
            @RequestParam String pincode,
            @AuthenticationPrincipal CustomUserDetails currentUser) {

        Cart cart = cartRepository.findById(cartId)
                .orElseThrow(() -> new RuntimeException("Cart Not Found"));

        if (cart.getBuyer() == null || !cart.getBuyer().getId().equals(currentUser.getAppUser().getId())) {
            return "redirect:/error";
        }

        Address address = new Address();
        address.setFullName(fullName);
        address.setStreet(street);
        address.setCity(city);
        address.setPincode(pincode);
        address.setBuyer(currentUser.getAppUser()); 

        address = addressRepository.save(address);

        try {
            if (cart.getCartItems() != null) {
                for (CartItem item : cart.getCartItems()) {
                    saleService.processSale(
                            item.getProduct().getId(),
                            item.getQuantity()
                    );
                }
            }
        } catch (Exception e) {
            System.out.println("Analytics tracking update exception: " + e.getMessage());
        }

        Order order = orderService.placeOrder(cart, address);

        if (order.getBuyer() == null) {
            order.setBuyer(currentUser.getAppUser()); 
            order = orderRepository.save(order); 
        }

        return "redirect:/orders/view/" + order.getId();
    }

    @GetMapping("/view/{id}")
    public String viewOrder(
            @PathVariable Long id, 
            @AuthenticationPrincipal CustomUserDetails currentUser, 
            Model model) {
            
        Order order = orderRepository.findById(id).orElseThrow();

        String role = currentUser.getAppUser().getRole();
        boolean isStaff = "ROLE_ADMIN".equals(role) || "ROLE_CASHIER".equals(role);
        boolean isOwner = order.getBuyer() != null && order.getBuyer().getId().equals(currentUser.getAppUser().getId());

        if (!isStaff && !isOwner) {
            return "redirect:/error"; 
        }

        model.addAttribute("order", order);
        return "order-details";
    }

    @PostMapping("/approve/{id}")
    public String approveOrder(
            @PathVariable Long id, 
            @AuthenticationPrincipal CustomUserDetails currentUser) {
            
        String userRole = currentUser.getAppUser().getRole();
        if (!"ROLE_ADMIN".equals(userRole) && !"ROLE_CASHIER".equals(userRole)) {
            return "redirect:/error";
        }

        Order order = orderRepository.findById(id).orElseThrow();
        if ("PENDING".equals(order.getStatus())) {
            order.setStatus("CONFIRMED");
            orderRepository.save(order);
        }

        return "redirect:/orders/view/" + id;
    }

    @PostMapping("/fail/{id}")
    public String markOrderAsFailed(
            @PathVariable Long id, 
            @AuthenticationPrincipal CustomUserDetails currentUser) {
            
        String userRole = currentUser.getAppUser().getRole();
        if (!"ROLE_ADMIN".equals(userRole) && !"ROLE_CASHIER".equals(userRole)) {
            return "redirect:/error";
        }

        Order order = orderRepository.findById(id).orElseThrow();
        if ("PENDING".equals(order.getStatus())) {
            order.setStatus("FAILED");
            orderRepository.save(order);
            
            orderService.cancelAndResetStock(order);
        }

        return "redirect:/orders/view/" + id;
    }

    // 📄 FIXED INVOICE DOWNLOAD ACCESS CONTROL LOGIC
    @GetMapping("/invoice/{id}")
    public ResponseEntity<InputStreamResource> downloadInvoice(
            @PathVariable Long id,
            @AuthenticationPrincipal CustomUserDetails currentUser) { 

        Order order = orderRepository.findById(id).orElseThrow();

        // Updated Security Context: Authorizes access if the user is an ADMIN, a CASHIER, OR the purchasing owner
        String role = currentUser.getAppUser().getRole();
        boolean isStaff = "ROLE_ADMIN".equals(role) || "ROLE_CASHIER".equals(role);
        boolean isOwner = order.getBuyer() != null && order.getBuyer().getId().equals(currentUser.getAppUser().getId());

        if (!isStaff && !isOwner) {
            return ResponseEntity.status(403).build(); 
        }

        ByteArrayInputStream pdf = pdfService.generateInvoice(order);

        HttpHeaders headers = new HttpHeaders();
        headers.add("Content-Disposition", "inline; filename=invoice.pdf");

        return ResponseEntity
                .ok()
                .headers(headers)
                .contentType(MediaType.APPLICATION_PDF)
                .body(new InputStreamResource(pdf));
    }

    @GetMapping("/my-orders")
    public String viewMyOrders(
            @AuthenticationPrincipal CustomUserDetails currentUser, 
            Model model) {
            
        List<Order> userOrders = orderRepository.findByBuyer(currentUser.getAppUser()); 
        model.addAttribute("orders", userOrders);
        
        return "orders"; 
    }
}