package com.kiran.catalog.service;

import com.kiran.catalog.dto.ProductResponse;
import com.kiran.catalog.dto.SearchResponse;
import com.kiran.catalog.model.Category;
import com.kiran.catalog.model.Product;
import com.kiran.catalog.repository.ProductSearchRepository;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class ProductSearchService {
    private final ProductSearchRepository repository;
    public ProductSearchService(ProductSearchRepository repository) { this.repository = repository; }

    public SearchResponse search(String rawQuery, String rawCategory, Integer rawPage, Integer rawSize) {
        String q = rawQuery == null ? "" : rawQuery.trim().toLowerCase(java.util.Locale.ROOT);
        if (q.length() > 80) throw new IllegalArgumentException("q must be at most 80 characters");
        String categoryValue = rawCategory == null ? "" : rawCategory.trim();
        Category category = null;
        if (!categoryValue.isEmpty()) {
            try { category = Category.valueOf(categoryValue); }
            catch (IllegalArgumentException ex) { throw new IllegalArgumentException("category must be TOOLS, OFFICE, or ELECTRONICS"); }
        }
        int page = rawPage == null ? 0 : rawPage;
        int size = rawSize == null ? 20 : rawSize;
        if (page < 0 || page > 1000) throw new IllegalArgumentException("page must be between 0 and 1000");
        if (size < 1 || size > 100) throw new IllegalArgumentException("size must be between 1 and 100");

        long total = repository.count(q, category);
        List<ProductResponse> items = repository.search(q, category, page, size).stream()
            .map(p -> new ProductResponse(p.getId(), p.getName(), p.getCategory(), p.getPriceCents())).toList();
        long totalPages = total == 0 ? 0 : (total + size - 1) / size;
        return new SearchResponse(items, page, size, total, totalPages);
    }
}
