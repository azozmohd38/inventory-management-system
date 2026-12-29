package com.codeline.inventory.repository;

import com.codeline.inventory.model.StockMovement;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface StockMovementRepository extends JpaRepository<StockMovement, Long> {
    List<StockMovement> findAllByOrderByCreatedAtDesc();
    boolean existsByProductId(Long productId);
}

