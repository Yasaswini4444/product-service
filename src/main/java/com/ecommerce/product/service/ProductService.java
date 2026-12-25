
package com.ecommerce.product.service;

import java.util.List;
import java.util.Map;
import com.ecommerce.product.dto.ProductRequestDTO;
import com.ecommerce.product.dto.ProductResponseDTO;
import com.ecommerce.product.entity.Product;

public interface ProductService {
	ProductResponseDTO createProduct(ProductRequestDTO dto);
	List<ProductResponseDTO> getAllProducts();
	ProductResponseDTO getProductById(Long id);
	ProductResponseDTO updateProduct(Long id, ProductRequestDTO dto);
	void deleteProduct(Long id);
	ProductResponseDTO patchProduct(Long id, Product updatedProduct);
}
