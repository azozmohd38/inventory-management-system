package com.codeline.inventory.repository;

import com.codeline.inventory.model.Inventory;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface InventoryRepository extends JpaRepository<Inventory, Long> {
    Optional<Inventory> findByProductIdAndWarehouseId(Long productId, Long warehouseId);
    boolean existsByProductId(Long productId);
    List<Inventory> findByWarehouseId(Long warehouseId);
}

