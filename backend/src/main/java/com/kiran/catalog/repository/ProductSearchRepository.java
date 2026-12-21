package com.kiran.catalog.repository;

import com.kiran.catalog.model.Category;
import com.kiran.catalog.model.Product;
import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Repository;

@Repository
public class ProductSearchRepository {
    private final MongoTemplate mongoTemplate;
    public ProductSearchRepository(MongoTemplate mongoTemplate) { this.mongoTemplate = mongoTemplate; }

    public List<Product> search(String prefix, Category category, int page, int size) {
        Query query = buildQuery(prefix, category);
        query.with(Sort.by(Sort.Order.asc("nameKey"), Sort.Order.asc("_id")));
        query.skip((long) page * size).limit(size);
        return mongoTemplate.find(query, Product.class);
    }

    public long count(String prefix, Category category) {
        return mongoTemplate.count(buildQuery(prefix, category), Product.class);
    }

    private Query buildQuery(String prefix, Category category) {
        Criteria criteria = Criteria.where("active").is(true);
        if (!prefix.isEmpty()) {
            // Lexicographic range implements a literal prefix search without compiling user input as regex.
            criteria.and("nameKey").gte(prefix).lt(prefix + "\uffff");
        }
        if (category != null) criteria.and("category").is(category);
        return new Query(criteria);
    }
}
