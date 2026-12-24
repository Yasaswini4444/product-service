package com.ecommerce.product.entity;
import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "products")
@Data
public class Product {
	 @Id
	    @GeneratedValue(strategy = GenerationType.IDENTITY)
	    private Long id;

	    @Column(nullable = false, length = 150)
	    private String name;

	    @Column(length = 500)
	    private String description;

	    @Column(nullable = false, precision = 10, scale = 2)
	    private BigDecimal price;

	    private Integer quantity;

	    private String category;

	    private Boolean active = true;

	    private LocalDateTime createdAt;

	    private LocalDateTime updatedAt;
}
