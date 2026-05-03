package com.nikhil.shophub.dto;

import com.nikhil.shophub.model.Order;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

public record OrderResponse(
        Long id,
        String customerName,
        String customerEmail,
        String address,
        BigDecimal total,
        String status,
        OffsetDateTime createdAt,
        List<Item> items
) {
    public record Item(Long productId, String name, Integer quantity, BigDecimal unitPrice) {}

    public static OrderResponse from(Order o) {
        var items = o.getItems().stream().map(i ->
            new Item(i.getProduct().getId(), i.getProduct().getName(), i.getQuantity(), i.getUnitPrice())
        ).toList();
        return new OrderResponse(o.getId(), o.getCustomerName(), o.getCustomerEmail(),
                o.getAddress(), o.getTotal(), o.getStatus(), o.getCreatedAt(), items);
    }
}
