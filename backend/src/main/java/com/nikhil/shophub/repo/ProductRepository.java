package com.nikhil.shophub.repo;

import com.nikhil.shophub.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ProductRepository extends JpaRepository<Product, Long> {

    @Query("""
        SELECT p FROM Product p
        WHERE (:q IS NULL OR LOWER(p.name) LIKE LOWER(CONCAT('%', :q, '%')))
          AND (:category IS NULL OR p.category = :category)
        ORDER BY p.id
    """)
    List<Product> search(@Param("q") String q, @Param("category") String category);
}
