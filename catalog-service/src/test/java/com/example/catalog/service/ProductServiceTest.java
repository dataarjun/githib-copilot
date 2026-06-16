package com.example.catalog.service;

import com.example.catalog.dto.ProductDto;
import com.example.catalog.exception.ResourceNotFoundException;
import com.example.catalog.mapper.ProductMapper;
import com.example.catalog.model.Product;
import com.example.catalog.repository.ProductRepository;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("ProductService Unit Tests")
class ProductServiceTest {

    @Mock private ProductRepository productRepository;
    @Mock private ProductMapper productMapper;
    @InjectMocks private ProductService productService;

    // ── Test Fixtures ──────────────────────────────────────
    static Product aProduct() {
        return Product.builder()
            .id(1L).name("Widget Pro").sku("WGT-001")
            .description("A fine widget").price(BigDecimal.valueOf(29.99))
            .stockQuantity(100).active(true).build();
    }

    static ProductDto aProductDto() {
        return new ProductDto(1L, "Widget Pro", "WGT-001", "A fine widget",
            BigDecimal.valueOf(29.99), 100, true, null, null);
    }

    // ── findById ───────────────────────────────────────────
    @Nested @DisplayName("findById()")
    class FindById {

        @Test
        @DisplayName("returns ProductDto when product exists")
        void findById_returnsDto_whenProductExists() {
            // Arrange
            when(productRepository.findById(1L)).thenReturn(Optional.of(aProduct()));
            when(productMapper.toDto(any(Product.class))).thenReturn(aProductDto());

            // Act
            ProductDto result = productService.findById(1L);

            // Assert
            assertThat(result).isNotNull();
            assertThat(result.sku()).isEqualTo("WGT-001");
            verify(productRepository).findById(1L);
        }

        @Test
        @DisplayName("throws ResourceNotFoundException when product missing")
        void findById_throwsResourceNotFoundException_whenProductMissing() {
            // Arrange
            when(productRepository.findById(99L)).thenReturn(Optional.empty());

            // Act & Assert
            assertThatThrownBy(() -> productService.findById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");
        }
    }

    // ── create ────────────────────────────────────────────
    @Nested @DisplayName("create()")
    class Create {

        @Test
        @DisplayName("saves and returns ProductDto")
        void create_savesProduct_andReturnsDto() {
            // Arrange
            Product entity = aProduct(); entity.setId(null);
            when(productMapper.toEntity(any())).thenReturn(entity);
            when(productRepository.save(any())).thenReturn(aProduct());
            when(productMapper.toDto(any())).thenReturn(aProductDto());

            // Act
            ProductDto result = productService.create(aProductDto());

            // Assert
            assertThat(result.id()).isEqualTo(1L);
            verify(productRepository).save(entity);
        }
    }

    // ── delete ────────────────────────────────────────────
    @Nested @DisplayName("delete()")
    class Delete {

        @Test
        @DisplayName("deletes product when it exists")
        void delete_deletesProduct_whenExists() {
            // Arrange
            when(productRepository.existsById(1L)).thenReturn(true);

            // Act
            productService.delete(1L);

            // Assert
            verify(productRepository).deleteById(1L);
        }

        @Test
        @DisplayName("throws ResourceNotFoundException when product missing")
        void delete_throwsResourceNotFoundException_whenMissing() {
            // Arrange
            when(productRepository.existsById(99L)).thenReturn(false);

            // Act & Assert
            assertThatThrownBy(() -> productService.delete(99L))
                .isInstanceOf(ResourceNotFoundException.class);
            verify(productRepository, never()).deleteById(any());
        }
    }
}
