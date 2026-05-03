package com.nikhil.shophub.dto;

import com.nikhil.shophub.model.Product;
import java.math.BigDecimal;

public record ProductDto(
        Long id, String name, String description, BigDecimal price,
        String category, String imageUrl, Integer stock
) {
    public static ProductDto from(Product p) {
        return new ProductDto(p.getId(), p.getName(), p.getDescription(), p.getPrice(),
                p.getCategory(), p.getImageUrl(), p.getStock());
    }
}
