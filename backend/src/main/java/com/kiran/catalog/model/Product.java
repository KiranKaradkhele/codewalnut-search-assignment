package com.kiran.catalog.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "products")
@CompoundIndex(name = "active_name_id_idx", def = "{'active': 1, 'nameKey': 1, '_id': 1}")
@CompoundIndex(name = "active_category_name_id_idx", def = "{'active': 1, 'category': 1, 'nameKey': 1, '_id': 1}")
public class Product {
    @Id private String id;
    private String name;
    private String nameKey;
    private Category category;
    private int priceCents;
    private boolean active;

    public String getId() { return id; }
    public String getName() { return name; }
    public String getNameKey() { return nameKey; }
    public Category getCategory() { return category; }
    public int getPriceCents() { return priceCents; }
    public boolean isActive() { return active; }
    public void setId(String id) { this.id = id; }
    public void setName(String name) { this.name = name; }
    public void setNameKey(String nameKey) { this.nameKey = nameKey; }
    public void setCategory(Category category) { this.category = category; }
    public void setPriceCents(int priceCents) { this.priceCents = priceCents; }
    public void setActive(boolean active) { this.active = active; }
}
