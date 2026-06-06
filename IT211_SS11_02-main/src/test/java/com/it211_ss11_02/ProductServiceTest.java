package com.it211_ss11_02;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductService.ProductRepository productRepository;

    private ProductService productService;

    @BeforeEach
    void setUp() {
        productService = new ProductService(productRepository);
    }

    @Test
    @DisplayName("1. Thêm số lượng hợp lệ vào sản phẩm hiện có (Happy Path)")
    void should_IncreaseStock_When_QuantityChangeIsValidPositive() {
        // Given
        String productId = "PROD-001";
        ProductService.Product product = new ProductService.Product(productId, 10);
        when(productRepository.findById(productId)).thenReturn(Optional.of(product));
        when(productRepository.save(any(ProductService.Product.class))).thenReturn(product);

        // When
        int updatedStock = productService.updateStock(productId, 5);

        // Then
        assertThat(updatedStock).isEqualTo(15);
        assertThat(product.getStockQuantity()).isEqualTo(15);
        verify(productRepository, times(1)).save(product);
    }

    @Test
    @DisplayName("2. Trừ số lượng hợp lệ từ sản phẩm hiện có (Happy Path)")
    void should_DecreaseStock_When_QuantityChangeIsValidNegative() {
        // Given
        String productId = "PROD-001";
        ProductService.Product product = new ProductService.Product(productId, 10);
        when(productRepository.findById(productId)).thenReturn(Optional.of(product));
        when(productRepository.save(any(ProductService.Product.class))).thenReturn(product);

        // When
        int updatedStock = productService.updateStock(productId, -4);

        // Then
        assertThat(updatedStock).isEqualTo(6);
        assertThat(product.getStockQuantity()).isEqualTo(6);
        verify(productRepository, times(1)).save(product);
    }

    @Test
    @DisplayName("3. Cố gắng trừ số lượng lớn hơn tồn kho hiện có (Unhappy Path)")
    void should_ThrowException_When_ResultingStockIsNegative() {
        // Given
        String productId = "PROD-001";
        ProductService.Product product = new ProductService.Product(productId, 5);
        when(productRepository.findById(productId)).thenReturn(Optional.of(product));

        // When & Then
        assertThatThrownBy(() -> productService.updateStock(productId, -6))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Resulting stock cannot be negative");

        // Đảm bảo không lưu dữ liệu sai vào DB
        verify(productRepository, never()).save(any(ProductService.Product.class));
    }

    @Test
    @DisplayName("4. Cập nhật tồn kho cho sản phẩm không tồn tại (Unhappy Path)")
    void should_ThrowException_When_ProductDoesNotExist() {
        // Given
        String productId = "PROD-999";
        when(productRepository.findById(productId)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> productService.updateStock(productId, 5))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Product not found with ID: " + productId);

        verify(productRepository, never()).save(any(ProductService.Product.class));
    }

    @Test
    @DisplayName("5. Kiểm tra xem phương thức save được gọi đúng cách với data đã cập nhật")
    void should_VerifyRepositorySaveIsCalledWithCorrectData() {
        // Given
        String productId = "PROD-102";
        ProductService.Product product = new ProductService.Product(productId, 20);
        when(productRepository.findById(productId)).thenReturn(Optional.of(product));

        // Tận dụng ArgumentCaptor để bắt đối tượng truyền vào hàm save
        ArgumentCaptor<ProductService.Product> productCaptor = ArgumentCaptor.forClass(ProductService.Product.class);

        // When
        productService.updateStock(productId, 10);

        // Then
        verify(productRepository, times(1)).save(productCaptor.capture());
        ProductService.Product savedProduct = productCaptor.getValue();

        assertThat(savedProduct.getId()).isEqualTo(productId);
        assertThat(savedProduct.getStockQuantity()).isEqualTo(30);
    }
}