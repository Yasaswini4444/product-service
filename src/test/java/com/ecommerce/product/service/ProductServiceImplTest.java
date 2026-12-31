
package com.ecommerce.product.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

import com.ecommerce.product.dto.ProductMapper;
import com.ecommerce.product.dto.ProductRequestDTO;
import com.ecommerce.product.dto.ProductResponseDTO;
import com.ecommerce.product.entity.Product;
import com.ecommerce.product.exception.ResourceNotFoundException;
import com.ecommerce.product.repository.ProductRepository;

class ProductServiceImplTest {

    private ProductRepository productRepository;
    private ProductMapper productMapper;
    private ProductServiceImpl productService;

    @BeforeEach
    void setUp() {
        productRepository = mock(ProductRepository.class);
        productMapper = mock(ProductMapper.class);

        productService = new ProductServiceImpl(
                productRepository, productMapper);
    }

    // 1. CREATE PRODUCT
    @Test
    void testCreateProduct() {

        ProductRequestDTO requestDTO = mock(ProductRequestDTO.class);
        Product product = mock(Product.class);
        Product savedProduct = mock(Product.class);
        ProductResponseDTO responseDTO = mock(ProductResponseDTO.class);

        when(productMapper.toEntity(requestDTO)).thenReturn(product);
        when(productRepository.save(product)).thenReturn(savedProduct);
        when(productMapper.toResponseDTO(savedProduct)).thenReturn(responseDTO);

        ProductResponseDTO result = productService.createProduct(requestDTO);

        assertSame(responseDTO, result);

        verify(productMapper).toEntity(requestDTO);
        verify(productRepository).save(product);
        verify(productMapper).toResponseDTO(savedProduct);
    }

    // 2. GET ALL PRODUCTS
    @Test
    void testGetAllProducts() {

        Product product1 = mock(Product.class);
        Product product2 = mock(Product.class);

        ProductResponseDTO response1 = mock(ProductResponseDTO.class);
        ProductResponseDTO response2 = mock(ProductResponseDTO.class);

        when(productRepository.findAll())
                .thenReturn(List.of(product1, product2));

        when(productMapper.toResponseDTO(product1)).thenReturn(response1);
        when(productMapper.toResponseDTO(product2)).thenReturn(response2);

        List<ProductResponseDTO> result = productService.getAllProducts();

        assertEquals(2, result.size());
        assertSame(response1, result.get(0));
        assertSame(response2, result.get(1));

        verify(productRepository).findAll();
        verify(productMapper).toResponseDTO(product1);
        verify(productMapper).toResponseDTO(product2);
    }

    // 3. GET PRODUCT BY ID
    @Test
    void testGetProductById() {

        Long id = 1L;

        Product product = mock(Product.class);
        ProductResponseDTO responseDTO = mock(ProductResponseDTO.class);

        when(productRepository.findById(id))
                .thenReturn(Optional.of(product));

        when(productMapper.toResponseDTO(product)).thenReturn(responseDTO);

        ProductResponseDTO result = productService.getProductById(id);

        assertSame(responseDTO, result);

        verify(productRepository).findById(id);
        verify(productMapper).toResponseDTO(product);
    }

    // 4. GET PRODUCT BY INVALID ID
    @Test
    void testGetProductByIdNotFound() {

        Long id = 999L;

        when(productRepository.findById(id))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> productService.getProductById(id)
        );

        verify(productRepository).findById(id);
        verify(productMapper, never()).toResponseDTO(any());
    }

    // 5. UPDATE PRODUCT
    @Test
    void testUpdateProduct() {

        Long id = 1L;

        ProductRequestDTO requestDTO = mock(ProductRequestDTO.class);
        Product existingProduct = mock(Product.class);
        ProductResponseDTO responseDTO = mock(ProductResponseDTO.class);

        when(productRepository.findById(id))
                .thenReturn(Optional.of(existingProduct));

        when(requestDTO.getName()).thenReturn("Updated Laptop");
        when(requestDTO.getDescription()).thenReturn("Updated Description");
        when(requestDTO.getPrice()).thenReturn(new BigDecimal("95000"));
        when(requestDTO.getQuantity()).thenReturn(10);
        when(requestDTO.getCategory()).thenReturn("Electronics");

        when(productRepository.save(existingProduct))
                .thenReturn(existingProduct);

        when(productMapper.toResponseDTO(existingProduct))
                .thenReturn(responseDTO);

        ProductResponseDTO result =
                productService.updateProduct(id, requestDTO);

        assertSame(responseDTO, result);

        verify(existingProduct).setName("Updated Laptop");
        verify(existingProduct).setDescription("Updated Description");
        verify(existingProduct).setPrice(new BigDecimal("95000"));
        verify(existingProduct).setQuantity(10);
        verify(existingProduct).setCategory("Electronics");

        verify(productRepository).save(existingProduct);
        verify(productMapper).toResponseDTO(existingProduct);
    }

    // 6. UPDATE INVALID PRODUCT
    @Test
    void testUpdateProductNotFound() {

        Long id = 999L;
        ProductRequestDTO requestDTO = mock(ProductRequestDTO.class);

        when(productRepository.findById(id))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> productService.updateProduct(id, requestDTO)
        );

        verify(productRepository).findById(id);
        verify(productRepository, never()).save(any());
    }

    // 7. DELETE PRODUCT
    @Test
    void testDeleteProduct() {

        Long id = 1L;
        Product product = mock(Product.class);

        when(productRepository.findById(id))
                .thenReturn(Optional.of(product));

        assertDoesNotThrow(() -> productService.deleteProduct(id));

        verify(productRepository).findById(id);
        verify(productRepository).delete(product);
    }

    // 8. DELETE INVALID PRODUCT
    @Test
    void testDeleteProductNotFound() {

        Long id = 999L;

        when(productRepository.findById(id))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> productService.deleteProduct(id)
        );

        verify(productRepository).findById(id);
        verify(productRepository, never()).delete(any(Product.class));    }

    // 9. PATCH PRODUCT
    @Test
    void testPatchProduct() {

        Long id = 1L;

        Product existingProduct = mock(Product.class);
        Product updatedProduct = mock(Product.class);
        ProductResponseDTO responseDTO = mock(ProductResponseDTO.class);

        when(productRepository.findById(id))
                .thenReturn(Optional.of(existingProduct));

        when(updatedProduct.getName()).thenReturn("Updated Phone");
        when(updatedProduct.getCategory()).thenReturn(null);
        when(updatedProduct.getPrice()).thenReturn(null);
        when(updatedProduct.getQuantity()).thenReturn(null);

        when(productRepository.save(existingProduct))
                .thenReturn(existingProduct);

        when(productMapper.toResponseDTO(existingProduct))
                .thenReturn(responseDTO);

        ProductResponseDTO result =
                productService.patchProduct(id, updatedProduct);

        assertSame(responseDTO, result);

        verify(existingProduct).setName("Updated Phone");

        verify(existingProduct, never()).setCategory(any());
        verify(existingProduct, never()).setPrice(any());
        verify(existingProduct, never()).setQuantity(any());

        verify(productRepository).save(existingProduct);
        verify(productMapper).toResponseDTO(existingProduct);
    }

    // 10. SEARCH PRODUCTS
    @Test
    void testSearchProducts() {

        Pageable pageable = PageRequest.of(0, 5);

        Product product = mock(Product.class);
        ProductResponseDTO responseDTO = mock(ProductResponseDTO.class);

        Page<Product> productPage =
                new PageImpl<>(List.of(product), pageable, 1);

        when(productRepository.findAll(
                any(Specification.class), eq(pageable)))
                .thenReturn(productPage);

        when(productMapper.toResponseDTO(product))
                .thenReturn(responseDTO);

        Page<ProductResponseDTO> result =
                productService.searchProducts(
                        "Laptop",
                        "Electronics",
                        new BigDecimal("1000"),
                        new BigDecimal("100000"),
                        true,
                        pageable
                );

        assertEquals(1, result.getTotalElements());
        assertSame(responseDTO, result.getContent().get(0));

        verify(productRepository).findAll(
                any(Specification.class), eq(pageable));

        verify(productMapper).toResponseDTO(product);
    }
}
