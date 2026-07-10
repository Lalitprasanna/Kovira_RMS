package com.kovira.rms.service;

import com.kovira.rms.exception.ResourceNotFoundException;
import com.kovira.rms.model.Category;
import com.kovira.rms.model.Product;
import com.kovira.rms.repository.ProductRepository;
import com.kovira.rms.repository.CategoryRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    public ProductService(
            ProductRepository productRepository,
            CategoryRepository categoryRepository) {

        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
    }

    public List<Product> getAllProducts() {
        return productRepository.findByActiveTrue();
    }
    public Product saveProduct(
            Product product,
            Long categoryId) {

        Category category =
                categoryRepository.findById(categoryId)
                        .orElse(null);

        product.setCategory(category);

        return productRepository.save(product);
    }

    public Product getProductById(Long id) {

        return productRepository
                .findById(id)
                .orElseThrow();
    }

    public Product updateProduct(Product product) {

        return productRepository.save(product);
    }
    public void deleteProduct(Long id) {

        Product product =
                productRepository.findById(id)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Product not found"));

        product.setActive(false);

        productRepository.save(product);
    }
    public List<Product> searchProducts(
            String keyword) {

        return productRepository
                .findByNameContainingIgnoreCase(
                        keyword);
    }
    
}