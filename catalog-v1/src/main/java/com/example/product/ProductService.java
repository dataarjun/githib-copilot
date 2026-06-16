package com.example.product;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final ProductMapper productMapper;

    public ProductService(ProductRepository productRepository, ProductMapper productMapper) {
        this.productRepository = productRepository;
        this.productMapper = productMapper;
    }

    public List<ProductDto> getAllProducts() {
        return productRepository.findAll().stream()
            .map(productMapper::toDto)
            .toList();
    }

    public ProductDto getProductById(Long id) {
        Product product = productRepository.findById(id).get();
        return productMapper.toDto(product);
    }

    public ProductDto createProduct(ProductDto productDto) {
        Product product = productMapper.toEntity(productDto);
        Product savedProduct = productRepository.save(product);
        return productMapper.toDto(savedProduct);
    }

    public ProductDto updateProduct(Long id, ProductDto productDetailsDto) {
        Product product = productRepository.findById(id).get();
        product.setName(productDetailsDto.name());
        product.setDescription(productDetailsDto.description());
        product.setPrice(productDetailsDto.price());
        product.setQuantity(productDetailsDto.stockQuantity());
        Product updatedProduct = productRepository.save(product);
        return productMapper.toDto(updatedProduct);
    }

    public void deleteProduct(Long id) {
        productRepository.deleteById(id);
    }
}
