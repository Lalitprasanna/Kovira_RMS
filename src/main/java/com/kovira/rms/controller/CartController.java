package com.kovira.rms.controller;

import com.kovira.rms.model.Cart;
import com.kovira.rms.security.CustomUserDetails;
import com.kovira.rms.service.CartService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/cart")
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    // SECURED: Implicitly loads the user's personal cart 
    @GetMapping
    public String viewCart(@AuthenticationPrincipal CustomUserDetails currentUser, Model model) {
        Cart cart = cartService.getCart(currentUser.getAppUser());
        model.addAttribute("cart", cart);
        return "cart"; 
    }

    // SECURED: No incoming cartId payload can be spoofed anymore
    @PostMapping("/add")
    public String addToCart(
            @AuthenticationPrincipal CustomUserDetails currentUser,
            @RequestParam Long productId,
            @RequestParam Integer quantity) {
        cartService.addToCart(currentUser.getAppUser(), productId, quantity);
        return "redirect:/cart";
    }

    // SECURED: Validates that the item belongs to the user's cart before allowing removal
 // Change this line from @GetMapping to @PostMapping
    @PostMapping("/remove/{id}")
    public String removeItem(
            @PathVariable Long id, 
            @AuthenticationPrincipal CustomUserDetails currentUser) {
        
        Cart cart = cartService.getCart(currentUser.getAppUser());
        
        boolean ownsItem = cart.getCartItems().stream()
                .anyMatch(item -> item.getId().equals(id));
                
        if (ownsItem) {
            cartService.removeItem(id);
        }
        
        return "redirect:/cart";
    }
    
}