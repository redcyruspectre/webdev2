package com.redcy.webdev2.service;

import java.util.List;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.redcy.webdev2.dto.CategoryRequestDTO;
import com.redcy.webdev2.dto.CategoryResponseDTO;
import com.redcy.webdev2.exception.ResourceNotFoundException;
import com.redcy.webdev2.model.Category;
import com.redcy.webdev2.repository.CategoryRepository;
import com.redcy.webdev2.repository.ProductRepository;

@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;

    public CategoryService(CategoryRepository categoryRepository, ProductRepository productRepository) {
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
    }

    @Transactional(readOnly = true)
    public List<CategoryResponseDTO> findAll() {
        return categoryRepository.findAll().stream()
                .map(this::toResponseDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public CategoryResponseDTO findById(Long id) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category", id));
        return toResponseDTO(category);
    }

    @Transactional
    public CategoryResponseDTO create(CategoryRequestDTO request) {
        String trimmedName = request.getName().trim();
        if (categoryRepository.existsByNameIgnoreCase(trimmedName)) {
            throw new DataIntegrityViolationException("Category name '" + trimmedName + "' already exists.");
        }

        Category category = new Category(
                trimmedName,
                request.getDescription() != null ? request.getDescription().trim() : null
        );
        Category saved = categoryRepository.saveAndFlush(category);
        return toResponseDTO(saved);
    }

    @Transactional
    public CategoryResponseDTO update(Long id, CategoryRequestDTO request) {
        Category existing = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category", id));

        String trimmedName = request.getName().trim();
        if (categoryRepository.existsByNameIgnoreCaseAndIdNot(trimmedName, id)) {
            throw new DataIntegrityViolationException("Category name '" + trimmedName + "' already exists.");
        }

        existing.setName(trimmedName);
        existing.setDescription(request.getDescription() != null ? request.getDescription().trim() : null);
        Category saved = categoryRepository.saveAndFlush(existing);
        return toResponseDTO(saved);
    }

    @Transactional
    public void delete(Long id) {
        if (!categoryRepository.existsById(id)) {
            throw new ResourceNotFoundException("Category", id);
        }
        if (productRepository.existsByCategoryId(id)) {
            throw new DataIntegrityViolationException(
                    "Cannot delete category id " + id + " because it still has existing products."
            );
        }
        categoryRepository.deleteById(id);
    }

    private CategoryResponseDTO toResponseDTO(Category category) {
        int count = category.getProducts() != null ? category.getProducts().size() : 0;
        return new CategoryResponseDTO(
                category.getId(),
                category.getName(),
                category.getDescription(),
                count
        );
    }
}
