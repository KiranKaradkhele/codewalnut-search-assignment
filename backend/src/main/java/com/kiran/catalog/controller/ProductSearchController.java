package com.kiran.catalog.controller;

import com.kiran.catalog.dto.SearchResponse;
import com.kiran.catalog.service.ProductSearchService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/products")
public class ProductSearchController {
    private final ProductSearchService service;
    public ProductSearchController(ProductSearchService service) { this.service = service; }

    @GetMapping("/search")
    public SearchResponse search(
        @RequestParam(required = false) String q,
        @RequestParam(required = false) String category,
        @RequestParam(required = false) Integer page,
        @RequestParam(required = false) Integer size
    ) {
        return service.search(q, category, page, size);
    }
}
