package com.redcy.webdev2.controller;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.redcy.webdev2.model.Category;
import com.redcy.webdev2.model.Product;

@Controller
@RequestMapping("/products")
public class ProductController {

    private final List<Product> products = new ArrayList<>();
    private final AtomicLong nextId = new AtomicLong(1);

    public ProductController() {
        Category peripherals = new Category("Peripherals", "Input devices and desktop accessories");
        Category displays = new Category("Displays", "High-resolution computer monitors");
        Category accessories = new Category("Accessories", "Connectivity hubs and adapters");
        Category audio = new Category("Audio", "Headphones and studio audio gear");

        products.add(new Product(nextId.getAndIncrement(), "Mechanical Keyboard", 3200.00, peripherals));
        products.add(new Product(nextId.getAndIncrement(), "27-inch IPS Monitor", 12500.00, displays));
        products.add(new Product(nextId.getAndIncrement(), "Wireless Mouse", 1150.00, peripherals));
        products.add(new Product(nextId.getAndIncrement(), "USB-C Docking Station", 4500.00, accessories));
        products.add(new Product(nextId.getAndIncrement(), "Noise-Cancelling Headset", 5800.00, audio));
    }

    @GetMapping
    public String listProducts(Model model) {
        model.addAttribute("products", products);
        return "products";
    }

    @GetMapping("/{id}")
    public String getProductDetail(@PathVariable("id") Long id, Model model) {
        Optional<Product> found = findById(id);
        if (found.isEmpty()) {
            return "redirect:/products";
        }
        model.addAttribute("product", found.get());
        return "product-detail";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("product", new Product());
        return "product-form";
    }

    @PostMapping
    public String createProduct(@ModelAttribute("product") Product product, BindingResult result) {
        if (product.getName() == null || product.getName().isBlank()) {
            result.rejectValue("name", "error.product", "Product name is required.");
        }
        if (!result.hasFieldErrors("price") && (product.getPrice() == null || product.getPrice() < 0)) {
            result.rejectValue("price", "error.product", "Price must be a valid non-negative number.");
        }
        if (result.hasErrors()) {
            return "product-form";
        }

        Category category = product.getCategory();
        if (category == null || category.getName() == null || category.getName().isBlank()) {
            product.setCategory(new Category("General", "General store merchandise"));
        } else if (category.getDescription() == null || category.getDescription().isBlank()) {
            category.setDescription(category.getName().trim() + " products");
        }

        product.setId(nextId.getAndIncrement());
        products.add(product);
        return "redirect:/products";
    }

    private Optional<Product> findById(Long id) {
        return products.stream()
                .filter(product -> product.getId().equals(id))
                .findFirst();
    }
}
