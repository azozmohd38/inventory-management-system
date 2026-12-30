package com.codeline.inventory.service;

import com.codeline.inventory.model.*;
import com.codeline.inventory.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class InventoryService {
    private final ProductRepository products;
    private final WarehouseRepository warehouses;
    private final SupplierRepository suppliers;
    private final InventoryRepository inventory;
    private final StockMovementRepository movements;

    public InventoryService(ProductRepository products, WarehouseRepository warehouses,
                            SupplierRepository suppliers, InventoryRepository inventory,
                            StockMovementRepository movements) {
        this.products = products;
        this.warehouses = warehouses;
        this.suppliers = suppliers;
        this.inventory = inventory;
        this.movements = movements;
    }

    @Transactional
    public void moveStock(Long productId, Long warehouseId, Long supplierId,
                          MovementType type, int quantity, String note) {
        if (quantity <= 0 || type == null) {
            throw new IllegalArgumentException("Choose a movement type and a positive quantity.");
        }
        Product product = products.findById(productId)
                .orElseThrow(() -> new IllegalArgumentException("Product not found."));
        // Lock the warehouse so simultaneous movements cannot overspend stock.
        Warehouse warehouse = warehouses.findLockedById(warehouseId)
                .orElseThrow(() -> new IllegalArgumentException("Warehouse not found."));
        Supplier supplier = null;
        if (type == MovementType.IN && supplierId != null) {
            supplier = suppliers.findById(supplierId)
                    .orElseThrow(() -> new IllegalArgumentException("Supplier not found."));
        }
        Inventory item = inventory.findByProductIdAndWarehouseId(productId, warehouseId)
                .orElseGet(() -> {
                    Inventory newItem = new Inventory();
                    newItem.setProduct(product);
                    newItem.setWarehouse(warehouse);
                    return newItem;
                });

        if (type == MovementType.OUT && quantity > item.getQuantity()) {
            throw new IllegalArgumentException("Not enough stock. Available: " + item.getQuantity());
        }
        long newQuantity = (long) item.getQuantity() + (type == MovementType.IN ? quantity : -quantity);
        if (newQuantity > Integer.MAX_VALUE) {
            throw new IllegalArgumentException("Stock quantity is too large.");
        }
        item.setQuantity((int) newQuantity);
        inventory.save(item);

        StockMovement movement = new StockMovement();
        movement.setProduct(product);
        movement.setWarehouse(warehouse);
        movement.setSupplier(supplier);
        movement.setType(type);
        movement.setQuantity(quantity);
        movement.setCreatedAt(LocalDateTime.now());
        movement.setNote(note);
        movements.save(movement);
    }

    public List<Inventory> getStock(Long warehouseId) {
        return warehouseId == null ? inventory.findAll() : inventory.findByWarehouseId(warehouseId);
    }

    public List<StockMovement> getMovements() {
        return movements.findAllByOrderByCreatedAtDesc();
    }
}

