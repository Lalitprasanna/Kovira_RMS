package com.kovira.rms.repository;
import java.util.Optional;
import com.kovira.rms.model.Category;
import org.springframework.data.jpa.repository.JpaRepository;
public interface CategoryRepository
        extends JpaRepository<Category, Long> {
	Optional<Category> findById(Long id);
}