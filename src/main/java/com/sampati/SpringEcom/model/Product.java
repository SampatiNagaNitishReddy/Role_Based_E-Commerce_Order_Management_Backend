package com.sampati.SpringEcom.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Date;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    private String name;
    private String description;
    private String brand;
    private BigDecimal price;
    private String category;

    private Boolean productAvailability;
    private int stockQuantity;

    // Cloudinary fields
    private String imageUrl;     // Direct URL to show on frontend
    private String publicId;     // Unique ID for deleting/updating image in Cloudinary

    public Product(int id) {
        this.id = id;
    }
}
