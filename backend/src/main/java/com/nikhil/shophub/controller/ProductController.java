package com.nikhil.shophub.controller;

import com.nikhil.shophub.dto.ProductDto;
import com.nikhil.shophub.service.ProductService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService service;

    public ProductController(ProductService service) { this.service = service; }

    @GetMapping
    public List<ProductDto> list(@RequestParam(required = false) String q,
                                 @RequestParam(required = false) String category) {
        return service.search(q, category);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductDto> one(@PathVariable Long id) {
        ProductDto dto = service.findById(id);
        return dto == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(dto);
    }
}
