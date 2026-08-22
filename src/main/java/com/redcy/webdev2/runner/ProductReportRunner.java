package com.redcy.webdev2.runner;

import java.util.List;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import com.redcy.webdev2.service.ProductService;

@Component
public class ProductReportRunner implements CommandLineRunner {

    private static final double PRICE_THRESHOLD = 5000;

    private final ProductService productService;

    public ProductReportRunner(ProductService productService) {
        this.productService = productService;
    }

    @Override
    public void run(String... args) {
        String shopName = productService.getShopName();
        String currency = productService.getShopCurrency();
        List<String> qualifyingProducts = productService.getFormattedProductsAbovePrice(PRICE_THRESHOLD);

        System.out.println();
        System.out.println("================================");
        System.out.println("       PRODUCT REPORT");
        System.out.println("================================");
        System.out.println("Shop: " + shopName);
        System.out.println("Currency: " + currency);
        System.out.println();
        System.out.println("Products above " + currency + " " + productService.formatPrice(PRICE_THRESHOLD) + ":");
        System.out.println();
        qualifyingProducts.forEach(System.out::println);
        System.out.println("================================");
        System.out.println();
    }
}
