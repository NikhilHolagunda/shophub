package com.nikhil.shophub.controller;

import com.nikhil.shophub.dto.OrderRequest;
import com.nikhil.shophub.dto.OrderResponse;
import com.nikhil.shophub.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService service;

    public OrderController(OrderService service) { this.service = service; }

    @PostMapping
    public ResponseEntity<OrderResponse> place(@RequestBody @Valid OrderRequest req) {
        OrderResponse resp = service.place(req);
        return ResponseEntity.status(HttpStatus.CREATED).body(resp);
    }
}
