package com.kovira.rms.service;

import com.kovira.rms.model.*;
import com.kovira.rms.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final CartRepository cartRepository;

    public OrderService(
            OrderRepository orderRepository,
            ProductRepository productRepository,
            CartRepository cartRepository) {

        this.orderRepository = orderRepository;
        this.productRepository = productRepository;
        this.cartRepository = cartRepository;
    }

    @Transactional
    public Order placeOrder(Cart cart, Address address) {
        Order order = new Order();
        order.setBuyer(cart.getBuyer());
        order.setAddress(address);
        order.setOrderDate(LocalDateTime.now());
        order.setOrderNumber(UUID.randomUUID().toString().substring(0,8).toUpperCase());
        order.setStatus("PENDING");
        order.setTotalAmount(cart.getTotalAmount());

        for (CartItem cartItem : cart.getCartItems()) {
            Product product = cartItem.getProduct();

            if (product.getStock() < cartItem.getQuantity()) {
                throw new RuntimeException("Insufficient stock");
            }

            int remainingStock = product.getStock() - cartItem.getQuantity();
            product.setStock(remainingStock);
            productRepository.save(product);

            // 🚨 CONSOLE FALLBACK WARNING: Fires cleanly without requiring unstable SMTP imports
            if (remainingStock <= 5) {
                System.out.println("\n========================================================");
                System.out.println("🚨 🚨 [INVENTORY ALERT]: Product '" + product.getName() + "' is running low!");
                System.out.println("⚠️ Current available allocation workspace count: " + remainingStock + " left.");
                System.out.println("========================================================\n");
            }

            OrderItem item = new OrderItem();
            item.setOrder(order);
            item.setProduct(product);
            item.setQuantity(cartItem.getQuantity());
            item.setPrice(product.getPrice());
            order.getItems().add(item);
        }

        Order savedOrder = orderRepository.save(order);
        cart.getCartItems().clear();
        cart.setTotalAmount(0.0);
        cartRepository.save(cart);

        return savedOrder;
    }

    // 🔄 RESTORE LOGIC: Reverts deducted allocations back to the main inventory table if order fails
    @Transactional
    public void cancelAndResetStock(Order order) {
        if (order.getItems() != null) {
            for (OrderItem item : order.getItems()) {
                Product product = item.getProduct();
                int restoredStock = product.getStock() + item.getQuantity();
                product.setStock(restoredStock);
                productRepository.save(product);
                
                System.out.println("\n========================================================");
                System.out.println("🔄 [STOCK RESTORED]: Order tracking marked FAILED.");
                System.out.println("Product: '" + product.getName() + "' | Restored: +" + item.getQuantity() + " | New Total: " + restoredStock);
                System.out.println("========================================================\n");
            }
        }
    }
}