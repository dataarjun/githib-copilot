package com.example.catalog.service;

import com.example.catalog.dto.ProductDto;
import com.example.catalog.exception.ResourceNotFoundException;
import com.example.catalog.mapper.ProductMapper;
import com.example.catalog.model.Product;
import com.example.catalog.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProductService {

    private final ProductRepository productRepository;
    private final ProductMapper productMapper;

    @Transactional(readOnly = true)
    public Page<ProductDto> findAll(Pageable pageable) {
        log.info("Fetching all active products, page={}", pageable.getPageNumber());
        return productRepository.findByActiveTrue(pageable).map(productMapper::toDto);
    }

    @Transactional(readOnly = true)
    public ProductDto findById(Long id) {
        log.debug("Fetching product id={}", id);
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product", id));
        return productMapper.toDto(product);
    }

    @Transactional(readOnly = true)
    public Page<ProductDto> search(String keyword, Pageable pageable) {
        log.debug("Searching products keyword='{}'", keyword);
        return productRepository.search(keyword, pageable).map(productMapper::toDto);
    }

    @Transactional
    public ProductDto create(ProductDto dto) {
        log.info("Creating product sku={}", dto.sku());
        Product saved = productRepository.save(productMapper.toEntity(dto));
        return productMapper.toDto(saved);
    }

    @Transactional
    public ProductDto update(Long id, ProductDto dto) {
        log.info("Updating product id={}", id);
        Product existing = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product", id));
        productMapper.updateEntity(existing, dto);
        return productMapper.toDto(productRepository.save(existing));
    }

    @Transactional
    public void delete(Long id) {
        log.info("Deleting product id={}", id);
        if (!productRepository.existsById(id)) {
            throw new ResourceNotFoundException("Product", id);
        }
        productRepository.deleteById(id);
    }
}
