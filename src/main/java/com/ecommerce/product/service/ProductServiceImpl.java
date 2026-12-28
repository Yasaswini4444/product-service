
package com.ecommerce.product.service;

import java.util.List;
import java.math.BigDecimal;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

import com.ecommerce.product.dto.ProductMapper;
import com.ecommerce.product.dto.ProductRequestDTO;
import com.ecommerce.product.dto.ProductResponseDTO;
import com.ecommerce.product.entity.Product;
import com.ecommerce.product.repository.ProductRepository;
import com.ecommerce.product.exception.ResourceNotFoundException;
import com.ecommerce.product.specification.ProductSpecification;

@Service
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final ProductMapper productMapper;

    public ProductServiceImpl(ProductRepository productRepository,
                              ProductMapper productMapper) {
        this.productRepository = productRepository;
        this.productMapper = productMapper;
    }

    // CREATE PRODUCT
    @Override
    @CacheEvict(value = {
            "products",
            "productLists",
            "productSearch"
    }, allEntries = true)
    public ProductResponseDTO createProduct(ProductRequestDTO dto) {

        Product product = productMapper.toEntity(dto);
        Product savedProduct = productRepository.save(product);

        return productMapper.toResponseDTO(savedProduct);
    }

    // GET ALL PRODUCTS
    @Override
    @Cacheable(value = "productLists")
    public List<ProductResponseDTO> getAllProducts() {

        return productRepository.findAll()
                .stream()
                .map(product -> productMapper.toResponseDTO(product))
                .toList();
    }

    // GET PRODUCT BY ID
    @Override
    @Cacheable(value = "products", key = "#id")
    public ProductResponseDTO getProductById(Long id) {

        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Product not found with id: " + id
                ));

        return productMapper.toResponseDTO(product);
    }

    // UPDATE PRODUCT
    @Override
    @CacheEvict(value = {
            "products",
            "productLists",
            "productSearch"
    }, allEntries = true)
    public ProductResponseDTO updateProduct(Long id, ProductRequestDTO dto) {

        Product existingProduct = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Product not found with id: " + id
                ));

        existingProduct.setName(dto.getName());
        existingProduct.setDescription(dto.getDescription());
        existingProduct.setPrice(dto.getPrice());
        existingProduct.setQuantity(dto.getQuantity());
        existingProduct.setCategory(dto.getCategory());

        Product updatedProduct = productRepository.save(existingProduct);

        return productMapper.toResponseDTO(updatedProduct);
    }

    // DELETE PRODUCT
    @Override
    @CacheEvict(value = {
            "products",
            "productLists",
            "productSearch"
    }, allEntries = true)
    public void deleteProduct(Long id) {

        Product existingProduct = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Product not found with id: " + id
                ));

        productRepository.delete(existingProduct);
    }

    // PATCH PRODUCT
    @Override
    @CacheEvict(value = {
            "products",
            "productLists",
            "productSearch"
    }, allEntries = true)
    public ProductResponseDTO patchProduct(Long id, Product updatedProduct) {

        Product existingProduct = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Product not found with id: " + id
                ));

        if (updatedProduct.getName() != null) {
            existingProduct.setName(updatedProduct.getName());
        }

        if (updatedProduct.getCategory() != null) {
            existingProduct.setCategory(updatedProduct.getCategory());
        }

        if (updatedProduct.getPrice() != null) {
            existingProduct.setPrice(updatedProduct.getPrice());
        }

        if (updatedProduct.getQuantity() != null) {
            existingProduct.setQuantity(updatedProduct.getQuantity());
        }

        Product savedProduct = productRepository.save(existingProduct);

        return productMapper.toResponseDTO(savedProduct);
    }

    // SEARCH, FILTER, PAGINATION AND SORTING
    @Override
    @Cacheable(value = "productSearch")
    public Page<ProductResponseDTO> searchProducts(
            String name,
            String category,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            Boolean active,
            Pageable pageable) {

        Specification<Product> spec =
                (root, query, criteriaBuilder) -> criteriaBuilder.conjunction();

        if (name != null && !name.isBlank()) {
            spec = spec.and(ProductSpecification.hasName(name));
        }

        if (category != null && !category.isBlank()) {
            spec = spec.and(ProductSpecification.hasCategory(category));
        }

        if (minPrice != null) {
            spec = spec.and(ProductSpecification.hasMinPrice(minPrice));
        }

        if (maxPrice != null) {
            spec = spec.and(ProductSpecification.hasMaxPrice(maxPrice));
        }

        if (active != null) {
            spec = spec.and(ProductSpecification.hasActiveStatus(active));
        }

        return productRepository.findAll(spec, pageable)
                .map(product -> productMapper.toResponseDTO(product));
    }
}
