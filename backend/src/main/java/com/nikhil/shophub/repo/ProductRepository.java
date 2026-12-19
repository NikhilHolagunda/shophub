package com.nikhil.shophub.repo;

import com.nikhil.shophub.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ProductRepository extends JpaRepository<Product, Long> {

    // The casts tell Hibernate the parameters are text. Without them a null :q is sent as bytea
    // when this is the first query the app runs, and PostgreSQL fails with "lower(bytea)".
    @Query("""
        SELECT p FROM Product p
        WHERE (CAST(:q AS String) IS NULL OR LOWER(p.name) LIKE LOWER(CONCAT('%', CAST(:q AS String), '%')))
          AND (CAST(:category AS String) IS NULL OR p.category = CAST(:category AS String))
        ORDER BY p.id
    """)
    List<Product> search(@Param("q") String q, @Param("category") String category);
}
