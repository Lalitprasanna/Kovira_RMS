package com.kovira.rms.controller;

import com.kovira.rms.model.AppUser;
import com.kovira.rms.model.Cart;
import com.kovira.rms.security.CustomUserDetails;
import com.kovira.rms.service.CartService;
import com.kovira.rms.service.AddressService; // Ensure you have an AddressService or AddressRepository
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/checkout")
public class CheckoutController {

    private final CartService cartService;
    private final AddressService addressService; // Added to fetch user delivery locations

    public CheckoutController(CartService cartService, AddressService addressService) {
        this.cartService = cartService;
        this.addressService = addressService;
    }

    @GetMapping
    public String viewCheckoutPage(
            @RequestParam(value = "cartId", defaultValue = "1") Long cartId, 
            @AuthenticationPrincipal CustomUserDetails userDetails,
            Model model) {
        try {
            Cart cart = cartService.getCart(cartId);
            model.addAttribute("cart", cart);

            AppUser currentUser = userDetails.getAppUser();
            model.addAttribute("addresses", addressService.getAddressesByUser(currentUser));

            // ➕ ADD THIS LINE: Pass a blank address object for manual input form binding
            model.addAttribute("manualAddress", new com.kovira.rms.model.Address()); 

            return "checkout"; 
            
        } catch (Exception e) {
            return "redirect:/cart/" + cartId + "?error=CheckoutInitializationFailed";
        }
    }
 }