package com.redcy.webdev2.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.redcy.webdev2.config.ShopProperties;
import com.redcy.webdev2.model.Product;
import com.redcy.webdev2.repository.ProductRepository;

@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final ShopProperties shopProperties;

    public ProductService(ProductRepository productRepository, ShopProperties shopProperties) {
        this.productRepository = productRepository;
        this.shopProperties = shopProperties;
    }

    public String getShopName() {
        return shopProperties.getName();
    }

    public String getShopCurrency() {
        return shopProperties.getCurrency();
    }

    public List<Product> getProductsAbovePrice(double priceThreshold) {
        return productRepository.findAll().stream()
                .filter(product -> product.getPrice() > priceThreshold)
                .toList();
    }

    public String formatPrice(double price) {
        if (price == Math.floor(price)) {
            return String.valueOf((long) price);
        }
        return String.valueOf(price);
    }

    public String formatProduct(Product product) {
        return product.getName() + " - " + shopProperties.getCurrency() + " " + formatPrice(product.getPrice());
    }

    public List<String> getFormattedProductsAbovePrice(double priceThreshold) {
        return getProductsAbovePrice(priceThreshold).stream()
                .map(this::formatProduct)
                .toList();
    }
}
