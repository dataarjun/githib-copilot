package com.example.catalog.controller;

import com.example.catalog.dto.ProductDto;
import com.example.catalog.exception.ResourceNotFoundException;
import com.example.catalog.service.ProductService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.*;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ProductController.class)
@DisplayName("ProductController Integration Tests")
class ProductControllerIT {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @MockBean  private ProductService productService;

    static ProductDto aProductDto() {
        return new ProductDto(1L, "Widget Pro", "WGT-001", "A fine widget",
            BigDecimal.valueOf(29.99), 100, true, null, null);
    }

    @Test
    @DisplayName("GET /api/v1/products returns 200 with product list")
    void getAll_returns200_withProducts() throws Exception {
        Page<ProductDto> page = new PageImpl<>(List.of(aProductDto()));
        when(productService.findAll(any(Pageable.class))).thenReturn(page);

        mockMvc.perform(get("/api/v1/products"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content[0].sku").value("WGT-001"));
    }

    @Test
    @DisplayName("GET /api/v1/products/{id} returns 200 when found")
    void getById_returns200_whenFound() throws Exception {
        when(productService.findById(1L)).thenReturn(aProductDto());

        mockMvc.perform(get("/api/v1/products/1"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.name").value("Widget Pro"));
    }

    @Test
    @DisplayName("GET /api/v1/products/{id} returns 404 when missing")
    void getById_returns404_whenMissing() throws Exception {
        when(productService.findById(99L))
            .thenThrow(new ResourceNotFoundException("Product", 99L));

        mockMvc.perform(get("/api/v1/products/99"))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    @DisplayName("POST /api/v1/products returns 201 Created with Location header")
    void create_returns201_withLocationHeader() throws Exception {
        ProductDto dto = new ProductDto(null, "Widget Pro", "WGT-001", "Desc",
            BigDecimal.valueOf(29.99), 50, true, null, null);
        when(productService.create(any())).thenReturn(aProductDto());

        mockMvc.perform(post("/api/v1/products")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
            .andExpect(status().isCreated())
            .andExpect(header().exists("Location"))
            .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    @DisplayName("POST /api/v1/products returns 400 when name is blank")
    void create_returns400_whenNameBlank() throws Exception {
        ProductDto invalid = new ProductDto(null, "", "WGT-002", null,
            BigDecimal.ONE, 10, true, null, null);

        mockMvc.perform(post("/api/v1/products")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalid)))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.fieldErrors[0].field").value("name"));
    }

    @Test
    @DisplayName("DELETE /api/v1/products/{id} returns 204 No Content")
    void delete_returns204_whenDeleted() throws Exception {
        mockMvc.perform(delete("/api/v1/products/1"))
            .andExpect(status().isNoContent());
    }
}
