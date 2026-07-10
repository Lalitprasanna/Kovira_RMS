package com.kovira.rms.repository;
import java.util.List;
import com.kovira.rms.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductRepository
        extends JpaRepository<Product, Long> {
	List<Product> findByActiveTrue();
	List<Product> findByNameContainingIgnoreCase(String keyword);
	
}