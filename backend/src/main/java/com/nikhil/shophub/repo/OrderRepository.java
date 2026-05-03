package com.nikhil.shophub.repo;

import com.nikhil.shophub.model.Order;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrderRepository extends JpaRepository<Order, Long> {
    List<Order> findTop50ByOrderByCreatedAtDesc();
}
