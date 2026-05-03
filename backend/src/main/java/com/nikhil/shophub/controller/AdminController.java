package com.nikhil.shophub.controller;

import com.nikhil.shophub.dto.OrderResponse;
import com.nikhil.shophub.service.OrderService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
public class AdminController {
    private final OrderService orders;

    public AdminController(OrderService orders) { this.orders = orders; }

    @GetMapping("/orders")
    public List<OrderResponse> recentOrders() {
        return orders.recent();
    }
}
