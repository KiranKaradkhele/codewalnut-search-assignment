package com.kiran.catalog.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.kiran.catalog.dto.SearchResponse;
import com.kiran.catalog.model.Product;
import com.kiran.catalog.repository.ProductSearchRepository;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ProductSearchServiceTest {
    private ProductSearchRepository repository;
    private ProductSearchService service;

    @BeforeEach void setUp() {
        repository = mock(ProductSearchRepository.class);
        service = new ProductSearchService(repository);
    }

    @Test void trimsAndNormalizesPrefixAndCalculatesPages() {
        when(repository.count("alpha", null)).thenReturn(3L);
        when(repository.search("alpha", null, 0, 2)).thenReturn(List.of());
        SearchResponse response = service.search(" ALPHA ", "", 0, 2);
        assertEquals(3L, response.total());
        assertEquals(2L, response.totalPages());
        assertEquals(2, response.size());
        verify(repository).search("alpha", null, 0, 2);
    }

    @Test void rejectsInvalidPageAndSizeAndLongQuery() {
        assertThrows(IllegalArgumentException.class, () -> service.search("", null, -1, 20));
        assertThrows(IllegalArgumentException.class, () -> service.search("", null, 0, 101));
        assertThrows(IllegalArgumentException.class, () -> service.search("x".repeat(81), null, 0, 20));
    }

    @Test void rejectsUnknownCategory() {
        assertThrows(IllegalArgumentException.class, () -> service.search("", "TO", 0, 20));
    }

    @Test void emptyResultHasZeroPages() {
        when(repository.count("", null)).thenReturn(0L);
        when(repository.search("", null, 0, 20)).thenReturn(List.of());
        assertEquals(0L, service.search("", null, null, null).totalPages());
    }
}
