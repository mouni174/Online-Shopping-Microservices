package com.ecommerce.productservice.service;

import com.ecommerce.productservice.entity.Product;
import com.ecommerce.productservice.exception.ProductNotFoundException;
import com.ecommerce.productservice.repository.ProductRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private ProductService productService;

    @Test
    void addProductSavesProductWithoutClientId() {
        Product product = new Product("Tea", "Green tea", new BigDecimal("4.25"), 8);
        product.setId(99L);
        when(productRepository.save(any(Product.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Product result = productService.addProduct(product);

        assertNull(result.getId());
        verify(productRepository).save(product);
    }

    @Test
    void getAllProductsReturnsRepositoryResults() {
        List<Product> products = List.of(new Product("Tea", "Green tea", new BigDecimal("4.25"), 8));
        when(productRepository.findAll()).thenReturn(products);

        assertEquals(products, productService.getAllProducts());
    }

    @Test
    void getProductByIdReturnsProduct() {
        Product product = new Product("Tea", "Green tea", new BigDecimal("4.25"), 8);
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));

        assertEquals(product, productService.getProductById(1L));
    }

    @Test
    void getProductByIdThrowsWhenMissing() {
        when(productRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(ProductNotFoundException.class, () -> productService.getProductById(1L));
    }

    @Test
    void updateProductCopiesMutableFields() {
        Product existing = new Product("Tea", "Old", new BigDecimal("4.25"), 8);
        Product update = new Product("Coffee", "New", new BigDecimal("5.00"), 3);
        when(productRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(productRepository.save(existing)).thenReturn(existing);

        Product result = productService.updateProduct(1L, update);

        assertEquals("Coffee", result.getName());
        assertEquals("New", result.getDescription());
        assertEquals(new BigDecimal("5.00"), result.getPrice());
        assertEquals(3, result.getQuantity());
    }

    @Test
    void deleteProductDeletesExistingProduct() {
        Product product = new Product("Tea", "Green tea", new BigDecimal("4.25"), 8);
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));

        productService.deleteProduct(1L);

        verify(productRepository).delete(product);
    }
}
