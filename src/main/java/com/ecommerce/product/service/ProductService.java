
package com.ecommerce.product.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import com.ecommerce.product.dto.ProductRequestDTO;
import com.ecommerce.product.dto.ProductResponseDTO;
import com.ecommerce.product.entity.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
public interface ProductService {
	ProductResponseDTO createProduct(ProductRequestDTO dto);
	List<ProductResponseDTO> getAllProducts();
	ProductResponseDTO getProductById(Long id);
	ProductResponseDTO updateProduct(Long id, ProductRequestDTO dto);
	void deleteProduct(Long id);
	ProductResponseDTO patchProduct(Long id, Product updatedProduct);
	Page<ProductResponseDTO> searchProducts(
		    String name,
		    String category,
		    BigDecimal minPrice,
		    BigDecimal maxPrice,
		    Boolean active,
		    Pageable pageable

		);
}
