package com.redcy.webdev2.repository;

import java.util.List;

import org.springframework.stereotype.Repository;

import com.redcy.webdev2.model.Product;

@Repository
public class ProductRepository {

    private final List<Product> products = List.of(
            new Product("Laptop", 45000),
            new Product("Mouse", 800),
            new Product("Keyboard", 1500),
            new Product("Monitor", 12000),
            new Product("Headset", 2500),
            new Product("Printer", 8500)
    );

    public List<Product> findAll() {
        return products;
    }
}
