package com.ecommerce.product.entity;
import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.persistence.*;
import lombok.Data;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

@Entity
@Table(name = "products")
@Data
public class Product {
	 @Id
	    @GeneratedValue(strategy = GenerationType.IDENTITY)
	    private Long id;
	 @NotBlank(message = "Product name is required")
	    @Column(nullable = false, length = 150)
	    private String name;

	    @Column(length = 500)
	    private String description;
	    @NotNull(message = "Price is required")
	    @Positive(message = "Price must be greater than zero")
	    @Column(nullable = false, precision = 10, scale = 2)
	    private BigDecimal price;
	    
	    @NotNull(message = "Quantity is required")
	    @PositiveOrZero(message = "Quantity cannot be negative")
	    private Integer quantity;
	    @NotBlank(message = "Category is required")

	    private String category;

	    private Boolean active = true;

	    private LocalDateTime createdAt;

	    private LocalDateTime updatedAt;
	    @PrePersist
	    public void onCreate() {
	        createdAt = LocalDateTime.now();
	        updatedAt = LocalDateTime.now();
	    }

	    @PreUpdate
	    public void onUpdate() {
	        updatedAt = LocalDateTime.now();
	    }
}
