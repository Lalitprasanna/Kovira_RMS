package com.kovira.rms.service;

import com.kovira.rms.model.*;
import com.kovira.rms.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class CartService {

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;

    public CartService(
            CartRepository cartRepository,
            CartItemRepository cartItemRepository,
            ProductRepository productRepository) {
        this.cartRepository = cartRepository;
        this.cartItemRepository = cartItemRepository;
        this.productRepository = productRepository;
    }

    public Cart getCart(AppUser buyer) {
        return cartRepository.findByBuyer(buyer).orElseGet(() -> {
            Cart newCart = new Cart();
            newCart.setBuyer(buyer);
            newCart.setTotalAmount(0.0);
            return cartRepository.save(newCart);
        });
    }

    public void addToCart(AppUser buyer, Long productId, Integer quantity) {
        Cart cart = getCart(buyer);

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        if (product.getStock() < quantity) {
            throw new RuntimeException("Insufficient stock available");
        }

        CartItem existingItem = null;
        if (cart.getCartItems() != null) {
            for (CartItem item : cart.getCartItems()) {
                if (item.getProduct().getId().equals(productId)) {
                    existingItem = item;
                    break;
                }
            }
        }

        if (existingItem != null) {
            int newQuantity = existingItem.getQuantity() + quantity;
            if (product.getStock() < newQuantity) {
                throw new RuntimeException("Cannot add more. Inventory limit reached.");
            }
            existingItem.setQuantity(newQuantity);
            existingItem.setSubTotal(product.getPrice() * newQuantity);
            cartItemRepository.save(existingItem);
        } else {
            CartItem item = new CartItem();
            item.setCart(cart);
            item.setProduct(product);
            item.setQuantity(quantity);
            item.setSubTotal(product.getPrice() * quantity);
            cartItemRepository.save(item);
            cart.getCartItems().add(item);
        }

        calculateCartTotal(cart);
        cartRepository.save(cart);
    }

    // ✂️ FIXED: Properly severs relationship structures before database purging executions
    public void removeItem(Long itemId) {
        CartItem item = cartItemRepository.findById(itemId)
                .orElseThrow(() -> new RuntimeException("CartItem reference target not found"));

        Cart cart = item.getCart();
        if (cart != null && cart.getCartItems() != null) {
            // 1. Remove item from the parent cart's active list
            cart.getCartItems().remove(item);
            
            // 2. Recalculate your pricing figures cleanly
            calculateCartTotal(cart);
            
            // 3. Save parent adjustments state changes
            cartRepository.save(cart);
        }

        // 4. Safely purge the single unlinked child entity record row entry 
        cartItemRepository.delete(item);
        System.out.println("✂️ [CART REMOVAL LOG]: Purged item ID: " + itemId + " and updated cart total amount values.");
    }

    public void calculateCartTotal(Cart cart) {
        double total = 0;
        if (cart.getCartItems() != null) {
            for (CartItem item : cart.getCartItems()) {
                total += item.getSubTotal();
            }
        }
        cart.setTotalAmount(total);
    }
}