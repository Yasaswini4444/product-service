package com.ecommerce.product.specification;
import java.math.BigDecimal;
import org.springframework.data.jpa.domain.Specification;

import com.ecommerce.product.entity.Product;

public class ProductSpecification {
	public static Specification<Product> hasName(String name) {

	    return (root, query, criteriaBuilder) ->
	        criteriaBuilder.like(
	            criteriaBuilder.lower(root.get("name")),
	            "%" + name.toLowerCase() + "%"
	        );
	}
	public static Specification<Product> hasCategory(String category) {

	    return (root, query, criteriaBuilder) ->
	        criteriaBuilder.equal(
	            criteriaBuilder.lower(root.get("category")),
	            category.toLowerCase()
	        );
	}
	public static Specification<Product> hasMinPrice(BigDecimal minPrice) {

	    return (root, query, criteriaBuilder) ->
	        criteriaBuilder.greaterThanOrEqualTo(
	            root.get("price"),
	            minPrice
	        );
	}
	public static Specification<Product> hasMaxPrice(BigDecimal maxPrice) {

	    return (root, query, criteriaBuilder) ->
	        criteriaBuilder.lessThanOrEqualTo(
	            root.get("price"),
	            maxPrice
	        );
	}
	public static Specification<Product> hasActiveStatus(Boolean active) {

	    return (root, query, criteriaBuilder) ->
	        criteriaBuilder.equal(
	            root.get("active"),
	            active
	        );
	}
}