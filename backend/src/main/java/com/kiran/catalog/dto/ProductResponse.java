package com.kiran.catalog.dto;

import com.kiran.catalog.model.Category;

public record ProductResponse(String id, String name, Category category, int priceCents) {}
