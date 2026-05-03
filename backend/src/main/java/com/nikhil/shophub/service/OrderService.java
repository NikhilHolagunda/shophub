package com.nikhil.shophub.service;

import com.nikhil.shophub.dto.OrderRequest;
import com.nikhil.shophub.dto.OrderResponse;
import com.nikhil.shophub.model.Order;
import com.nikhil.shophub.model.OrderItem;
import com.nikhil.shophub.model.Product;
import com.nikhil.shophub.repo.OrderRepository;
import com.nikhil.shophub.repo.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import java.math.BigDecimal;
import java.util.List;

@Service
public class OrderService {

    private final OrderRepository orders;
    private final ProductRepository products;

    public OrderService(OrderRepository orders, ProductRepository products) {
        this.orders = orders;
        this.products = products;
    }

    @Transactional
    public OrderResponse place(OrderRequest req) {
        Order order = new Order();
        order.setCustomerName(req.customerName());
        order.setCustomerEmail(req.customerEmail());
        order.setAddress(req.address());

        BigDecimal total = BigDecimal.ZERO;

        for (var line : req.items()) {
            Product p = products.findById(line.productId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product " + line.productId()));

            if (p.getStock() < line.quantity()) {
                throw new ResponseStatusException(HttpStatus.CONFLICT,
                        "Insufficient stock for " + p.getName());
            }
            p.setStock(p.getStock() - line.quantity());

            OrderItem item = new OrderItem();
            item.setOrder(order);
            item.setProduct(p);
            item.setQuantity(line.quantity());
            item.setUnitPrice(p.getPrice());
            order.getItems().add(item);

            total = total.add(p.getPrice().multiply(BigDecimal.valueOf(line.quantity())));
        }

        order.setTotal(total);
        Order saved = orders.save(order);
        return OrderResponse.from(saved);
    }

    public List<OrderResponse> recent() {
        return orders.findTop50ByOrderByCreatedAtDesc().stream().map(OrderResponse::from).toList();
    }
}
