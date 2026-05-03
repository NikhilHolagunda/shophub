package com.nikhil.shophub.service;

import com.nikhil.shophub.dto.ProductDto;
import com.nikhil.shophub.repo.ProductRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProductService {
    private final ProductRepository repo;

    public ProductService(ProductRepository repo) { this.repo = repo; }

    public List<ProductDto> search(String q, String category) {
        String qq = (q == null || q.isBlank()) ? null : q;
        String cc = (category == null || category.isBlank()) ? null : category;
        return repo.search(qq, cc).stream().map(ProductDto::from).toList();
    }

    public ProductDto findById(Long id) {
        return repo.findById(id).map(ProductDto::from).orElse(null);
    }
}
