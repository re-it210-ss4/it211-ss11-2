package com.it211_ss11_02;

import java.util.Optional;

public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    /**
     * Cập nhật số lượng tồn kho của sản phẩm.
     * * @param productId      ID sản phẩm cần cập nhật
     * @param quantityChange Số lượng thay đổi (dương là nhập hàng, âm là xuất hàng/bán hàng)
     * @return Số lượng tồn kho mới sau khi cập nhật
     * @throws IllegalArgumentException nếu không tìm thấy sản phẩm hoặc tồn kho sau cập nhật < 0
     */
    public int updateStock(String productId, int quantityChange) {
        // Quy tắc 2: Sản phẩm phải tồn tại trong hệ thống
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new IllegalArgumentException("Product not found with ID: " + productId));

        int currentStock = product.getStockQuantity();
        int newStock = currentStock + quantityChange;

        // Quy tắc 1: Không cho phép số lượng tồn kho sản phẩm xuống dưới 0
        if (newStock < 0) {
            throw new IllegalArgumentException("Resulting stock cannot be negative. Current: "
                    + currentStock + ", Requested change: " + quantityChange);
        }

        product.setStockQuantity(newStock);

        // Quy tắc 3: Mọi thay đổi tồn kho phải được ghi nhận vào cơ sở dữ liệu
        productRepository.save(product);

        return newStock;
    }

    // Giả định các class/interface giữ nguyên cấu trúc nền tảng:
    public static class Product {
        private String id;
        private int stockQuantity;

        public Product(String id, int stockQuantity) {
            this.id = id;
            this.stockQuantity = stockQuantity;
        }

        public String getId() { return id; }
        public int getStockQuantity() { return stockQuantity; }
        public void setStockQuantity(int stockQuantity) { this.stockQuantity = stockQuantity; }
    }

    public interface ProductRepository {
        Optional<Product> findById(String id);
        Product save(Product product);
    }
}