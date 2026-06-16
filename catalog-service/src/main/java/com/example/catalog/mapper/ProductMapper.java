package com.example.catalog.mapper;

import com.example.catalog.dto.ProductDto;
import com.example.catalog.model.Product;
import org.springframework.stereotype.Component;

@Component
public class ProductMapper {

    public ProductDto toDto(Product product) {
        return new ProductDto(
            product.getId(), product.getName(), product.getSku(),
            product.getDescription(), product.getPrice(), product.getStockQuantity(),
            product.getActive(), product.getCreatedAt(), product.getUpdatedAt()
        );
    }

    public Product toEntity(ProductDto dto) {
        return Product.builder()
            .name(dto.name()).sku(dto.sku()).description(dto.description())
            .price(dto.price()).stockQuantity(dto.stockQuantity())
            .active(dto.active() != null ? dto.active() : true)
            .build();
    }

    public void updateEntity(Product existing, ProductDto dto) {
        existing.setName(dto.name());
        existing.setSku(dto.sku());
        existing.setDescription(dto.description());
        existing.setPrice(dto.price());
        existing.setStockQuantity(dto.stockQuantity());
        if (dto.active() != null) existing.setActive(dto.active());
    }
}
