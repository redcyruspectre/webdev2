package com.redcy.webdev2.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.redcy.webdev2.model.Product;

@Service
public class ProductService {

    public List<Product> filterProductsAbovePrice(List<Product> products, double priceThreshold) {
        return products.stream()
                .filter(product -> product.getPrice() > priceThreshold)
                .toList();
    }
}
