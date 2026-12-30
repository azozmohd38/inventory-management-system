package com.codeline.inventory.service;

import com.codeline.inventory.model.Product;
import com.codeline.inventory.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class ProductService {
    private final ProductRepository products;
    private final InventoryRepository inventory;
    private final StockMovementRepository movements;

    public ProductService(ProductRepository products, InventoryRepository inventory,
                          StockMovementRepository movements) {
        this.products = products;
        this.inventory = inventory;
        this.movements = movements;
    }

    public List<Product> search(String keyword) {
        if (keyword == null || keyword.isBlank()) return products.findAll();
        return products.findByNameContainingIgnoreCaseOrSkuContainingIgnoreCase(keyword, keyword);
    }

    public Product getById(Long id) {
        return products.findById(id).orElseThrow(() -> new IllegalArgumentException("Product not found."));
    }

    public Product save(Product product) {
        if (product.getName() == null || product.getName().isBlank()
                || product.getSku() == null || product.getSku().isBlank()) {
            throw new IllegalArgumentException("Name and SKU are required.");
        }
        if (product.getPrice() == null || product.getPrice().signum() < 0
                || product.getMinimumStock() < 0) {
            throw new IllegalArgumentException("Price and minimum stock cannot be negative.");
        }
        product.setName(product.getName().trim());
        product.setSku(product.getSku().trim());
        boolean exists = product.getId() == null ? products.existsBySkuIgnoreCase(product.getSku())
                : products.existsBySkuIgnoreCaseAndIdNot(product.getSku(), product.getId());
        if (exists) throw new IllegalArgumentException("This SKU is already used.");
        return products.save(product);
    }

    @Transactional
    public void delete(Long id) {
        if (inventory.existsByProductId(id) || movements.existsByProductId(id)) {
            throw new IllegalArgumentException("Product has stock records and cannot be deleted.");
        }
        products.deleteById(id);
    }
}

