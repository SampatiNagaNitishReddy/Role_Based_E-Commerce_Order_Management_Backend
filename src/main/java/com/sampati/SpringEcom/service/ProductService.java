package com.sampati.SpringEcom.service;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import com.sampati.SpringEcom.dto.ProductRequest;
import com.sampati.SpringEcom.dto.ProductResponse;
import com.sampati.SpringEcom.model.Product;
import com.sampati.SpringEcom.repo.ProductRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepo productRepository;
    private final Cloudinary cloudinary;

    public ProductResponse addProduct(ProductRequest request) {

        if (request.getName() == null || request.getName().isEmpty()) {
            throw new RuntimeException("Product name is required");
        }
        if (request.getPrice() == null) {
            throw new RuntimeException("Product price is required");
        }

        Product product = new Product();

        product.setName(request.getName());
        product.setDescription(request.getDescription());
        product.setBrand(request.getBrand());
        product.setPrice(request.getPrice());
        product.setCategory(request.getCategory());
        product.setProductAvailability(request.getProductAvailability());
        product.setStockQuantity(request.getStockQuantity());

        if (request.getImage() != null && !request.getImage().isEmpty()) {
            try {
                Map uploadResult = cloudinary.uploader().upload(
                        request.getImage().getBytes(),
                        ObjectUtils.asMap("folder", "spring_ecom")
                );

                product.setImageUrl(uploadResult.get("secure_url").toString());
                product.setPublicId(uploadResult.get("public_id").toString());

            } catch (Exception e) {
                throw new RuntimeException("Image upload failed: " + e.getMessage());
            }
        }

        Product saved = productRepository.save(product);

        return ProductResponse.builder()
                .id(saved.getId())
                .name(saved.getName())
                .imageUrl(saved.getImageUrl())
                .message("Product added successfully")
                .build();
    }



    public Product updateProduct(int id, ProductRequest request) {

        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        product.setName(request.getName());
        product.setDescription(request.getDescription());
        product.setBrand(request.getBrand());
        product.setPrice(request.getPrice());
        product.setCategory(request.getCategory());
        product.setProductAvailability(request.getProductAvailability());
        product.setStockQuantity(request.getStockQuantity());

        if (request.getImage() != null && !request.getImage().isEmpty()) {
            try {
                // delete old image
                if (product.getPublicId() != null) {
                    cloudinary.uploader().destroy(product.getPublicId(), ObjectUtils.emptyMap());
                }

                Map uploadResult = cloudinary.uploader().upload(
                        request.getImage().getBytes(),
                        ObjectUtils.asMap("folder", "spring_ecom")
                );

                product.setImageUrl(uploadResult.get("secure_url").toString());
                product.setPublicId(uploadResult.get("public_id").toString());

            } catch (Exception e) {
                throw new RuntimeException("Image upload failed: " + e.getMessage());
            }
        }

        return productRepository.save(product);
    }


    public void deleteProduct(int id) {

        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        try {
            if (product.getPublicId() != null) {
                cloudinary.uploader().destroy(product.getPublicId(), ObjectUtils.emptyMap());
            }
        } catch (Exception ignored) {}

        productRepository.delete(product);
    }

    public Product getProduct(int id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found"));
    }

    public java.util.List<Product> getAllProducts() {
        return productRepository.findAll();
    }
}
