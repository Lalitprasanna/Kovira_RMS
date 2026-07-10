package com.kovira.rms.repository;

import com.kovira.rms.model.Sale;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;
import java.util.Map;

public interface SaleRepository extends JpaRepository<Sale, Long> {

    // Aggregates rows matching quantitySold and totalAmount
    @Query("SELECT s.product.name as name, " +
           "SUM(s.quantitySold) as totalSold, " +
           "SUM(s.totalAmount) as revenue " +
           "FROM Sale s " +
           "GROUP BY s.product.name " +
           "ORDER BY totalSold DESC")
    List<Map<String, Object>> getSalesPerformanceReport();
}