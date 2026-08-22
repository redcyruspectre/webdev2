package com.redcy.webdev2.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.redcy.webdev2.model.Product;
import com.redcy.webdev2.repository.ProductRepository;

@Service
public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public List<Product> getProductsAbovePrice(double priceThreshold) {
        return productRepository.findAll().stream()
                .filter(product -> product.getPrice() > priceThreshold)
                .toList();
    }
}
