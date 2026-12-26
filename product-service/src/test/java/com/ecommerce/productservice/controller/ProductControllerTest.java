package com.ecommerce.productservice.controller;

import com.ecommerce.productservice.entity.Product;
import com.ecommerce.productservice.exception.ProductNotFoundException;
import com.ecommerce.productservice.service.ProductService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ProductController.class)
class ProductControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProductService productService;

    @Test
    void createProductReturnsCreated() throws Exception {
        when(productService.addProduct(any(Product.class))).thenAnswer(invocation -> invocation.getArgument(0));

        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Tea\",\"description\":\"Green tea\",\"price\":4.25,\"quantity\":8}"))
                .andExpect(status().isCreated());
    }

    @Test
    void createProductRejectsInvalidInput() throws Exception {
        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\" \",\"description\":\"Green tea\",\"price\":4.25,\"quantity\":8}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getAllProductsReturnsOk() throws Exception {
        when(productService.getAllProducts()).thenReturn(List.of());

        mockMvc.perform(get("/api/products")).andExpect(status().isOk());
    }

    @Test
    void getMissingProductReturnsNotFound() throws Exception {
        when(productService.getProductById(7L)).thenThrow(new ProductNotFoundException(7L));

        mockMvc.perform(get("/api/products/7")).andExpect(status().isNotFound());
    }

    @Test
    void updateProductReturnsOk() throws Exception {
        when(productService.updateProduct(org.mockito.ArgumentMatchers.eq(7L), any(Product.class)))
                .thenReturn(new Product("Tea", "Green tea", new BigDecimal("4.25"), 8));

        mockMvc.perform(put("/api/products/7")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Tea\",\"description\":\"Green tea\",\"price\":4.25,\"quantity\":8}"))
                .andExpect(status().isOk());
    }

    @Test
    void deleteProductReturnsNoContent() throws Exception {
        mockMvc.perform(delete("/api/products/7")).andExpect(status().isNoContent());
    }
}
