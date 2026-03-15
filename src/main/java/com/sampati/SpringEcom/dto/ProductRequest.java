package com.sampati.SpringEcom.dto;

import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;

@Data
public class ProductRequest {

    private String name;
    private String description;
    private String brand;
    private BigDecimal price;
    private String category;
    private Boolean productAvailability;
    private int stockQuantity;

    private MultipartFile image;  // file upload
}
