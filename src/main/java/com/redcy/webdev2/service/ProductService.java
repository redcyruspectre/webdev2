package com.redcy.webdev2.service;

import java.util.List;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.redcy.webdev2.dto.ProductRequestDTO;
import com.redcy.webdev2.dto.ProductResponseDTO;
import com.redcy.webdev2.exception.ResourceNotFoundException;
import com.redcy.webdev2.model.Category;
import com.redcy.webdev2.model.Product;
import com.redcy.webdev2.model.ProductStatus;
import com.redcy.webdev2.repository.CategoryRepository;
import com.redcy.webdev2.repository.ProductRepository;

@Service
public class ProductService {

    public static final int MAX_PAGE_SIZE = 50;

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    public ProductService(ProductRepository productRepository, CategoryRepository categoryRepository) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
    }

    @Transactional(readOnly = true)
    public Page<ProductResponseDTO> findAll(Pageable pageable, Long categoryId) {
        int cappedSize = Math.min(Math.max(pageable.getPageSize(), 1), MAX_PAGE_SIZE);
        int safePage = Math.max(pageable.getPageNumber(), 0);
        Pageable safePageable = PageRequest.of(safePage, cappedSize, pageable.getSort());

        Page<Product> page = (categoryId != null)
                ? productRepository.findByCategoryId(categoryId, safePageable)
                : productRepository.findAll(safePageable);

        return page.map(this::toResponseDTO);
    }

    @Transactional(readOnly = true)
    public ProductResponseDTO findById(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product", id));
        return toResponseDTO(product);
    }

    @Transactional(readOnly = true)
    public List<ProductResponseDTO> findByStatus(ProductStatus status) {
        return productRepository.findByProductStatus(status).stream()
                .map(this::toResponseDTO)
                .toList();
    }

    @Transactional
    public ProductResponseDTO create(ProductRequestDTO request) {
        String sku = request.getSku().trim();
        if (productRepository.existsBySku(sku)) {
            throw new DataIntegrityViolationException("Product SKU '" + sku + "' already exists.");
        }

        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category", request.getCategoryId()));

        Product product = new Product(
                request.getName().trim(),
                sku,
                request.getPrice(),
                request.getStockQuantity(),
                request.getStatus() != null ? request.getStatus() : ProductStatus.ACTIVE,
                category
        );

        Product saved = productRepository.saveAndFlush(product);
        return toResponseDTO(saved);
    }

    @Transactional
    public ProductResponseDTO update(Long id, ProductRequestDTO request) {
        Product existing = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product", id));

        String sku = request.getSku().trim();
        if (productRepository.existsBySkuAndIdNot(sku, id)) {
            throw new DataIntegrityViolationException("Product SKU '" + sku + "' already exists.");
        }

        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category", request.getCategoryId()));

        existing.setName(request.getName().trim());
        existing.setSku(sku);
        existing.setPrice(request.getPrice());
        existing.setStockQuantity(request.getStockQuantity());
        if (request.getStatus() != null) {
            existing.setStatus(request.getStatus());
        }
        existing.setCategory(category);

        Product saved = productRepository.saveAndFlush(existing);
        return toResponseDTO(saved);
    }

    @Transactional
    public void delete(Long id) {
        if (!productRepository.existsById(id)) {
            throw new ResourceNotFoundException("Product", id);
        }
        productRepository.deleteById(id);
    }

    private ProductResponseDTO toResponseDTO(Product product) {
        Category cat = product.getCategory();
        return new ProductResponseDTO(
                product.getId(),
                product.getName(),
                product.getSku(),
                product.getPrice(),
                product.getStockQuantity(),
                product.getStatus(),
                cat != null ? cat.getId() : null,
                cat != null ? cat.getName() : null
        );
    }
}
