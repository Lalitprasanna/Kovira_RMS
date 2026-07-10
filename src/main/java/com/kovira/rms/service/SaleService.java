package com.kovira.rms.service;

import com.kovira.rms.model.Product;
import com.kovira.rms.model.Sale;
import com.kovira.rms.repository.ProductRepository;
import com.kovira.rms.repository.SaleRepository;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender; // Explicit package mapping
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class SaleService {

    private final SaleRepository saleRepository;
    private final ProductRepository productRepository;
    private final JavaMailSender mailSender;

    // Standard constructor injection matches your existing structural pattern
    public SaleService(
            SaleRepository saleRepository,
            ProductRepository productRepository,
            JavaMailSender mailSender) {

        this.saleRepository = saleRepository;
        this.productRepository = productRepository;
        this.mailSender = mailSender;
    }

    @Transactional
    public void processSale(
            Long productId,
            Integer quantity) {

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product Not Found"));

        if (product.getStock() < quantity) {
            throw new RuntimeException("Insufficient stock");
        }

        // 1. Deduct inventory count
        product.setStock(product.getStock() - quantity);
        productRepository.save(product);

     // 2. Persist transaction instance logs
        Sale sale = new Sale();
        sale.setProduct(product);
        sale.setQuantitySold(quantity);
        sale.setSaleDate(LocalDateTime.now());
        sale.setTotalAmount(quantity * product.getPrice());
        saleRepository.save(sale);

        // 🛠️ FIX: Wrap this in a separate try-catch so it NEVER rolls back your sale record if email fails!
        try {
            if (product.getStock() <= 3) {
                sendLowStockEmailAlert(product);
            }
        } catch (Exception emailEx) {
            System.err.println("Email failed but sale was saved successfully: " + emailEx.getMessage());
        }
    }

    private void sendLowStockEmailAlert(Product product) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            
            // Set this to your actual system administrator's mailbox address
            message.setTo("admin@koviraheritage.com"); 
            message.setSubject("⚠️ CRITICAL STOCK ALERT: " + product.getName());
            
            String emailBody = "Attention Administrator,\n\n"
                    + "An automated inventory threshold safety trigger has been activated.\n\n"
                    + "====================================\n"
                    + "PRODUCT DETAILS\n"
                    + "====================================\n"
                    + "Product ID   : " + product.getId() + "\n"
                    + "Name         : " + product.getName() + "\n"
                    + "Current Stock: " + product.getStock() + " units remaining\n"
                    + "Status       : " + (product.getStock() == 0 ? "⚠️ COMPLETELY OUT OF STOCK" : "LOW STOCK WARNING") + "\n"
                    + "Timestamp    : " + LocalDateTime.now() + "\n\n"
                    + "Please update your supplier allocations or adjust resource items via the management dashboard immediately.\n\n"
                    + "Regards,\n"
                    + "Kovira Heritage RMS Automated Core";

            message.setText(emailBody);
            mailSender.send(message);
            System.out.println("ℹ️ Success: Stock threshold alert email dispatched for " + product.getName());
            
        } catch (Exception e) {
            // Log the error cleanly so it doesn't break or roll back the sale process itself
            System.err.println("❌ Critical Error: Failed to dispatch low stock notification email: " + e.getMessage());
        }
    }
}