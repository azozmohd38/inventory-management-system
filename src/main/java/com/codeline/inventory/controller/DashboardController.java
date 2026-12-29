package com.codeline.inventory.controller;

import com.codeline.inventory.model.*;
import com.codeline.inventory.repository.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Controller
public class DashboardController {
    private final ProductRepository products;
    private final WarehouseRepository warehouses;
    private final InventoryRepository inventory;
    private final StockMovementRepository movements;

    public DashboardController(ProductRepository products, WarehouseRepository warehouses,
                               InventoryRepository inventory, StockMovementRepository movements) {
        this.products = products;
        this.warehouses = warehouses;
        this.inventory = inventory;
        this.movements = movements;
    }

    @GetMapping({"/", "/dashboard"})
    public String dashboard(Model model) {
        List<Inventory> allStock = inventory.findAll();
        List<Product> allProducts = products.findAll();
        List<Inventory> lowStock = new ArrayList<>();
        long totalUnits = 0;
        BigDecimal stockValue = BigDecimal.ZERO;
        for (Inventory item : allStock) {
            totalUnits += item.getQuantity();
            stockValue = stockValue.add(item.getProduct().getPrice()
                    .multiply(BigDecimal.valueOf(item.getQuantity())));
            if (item.getQuantity() <= item.getProduct().getMinimumStock()) lowStock.add(item);
        }
        model.addAttribute("productCount", allProducts.size());
        model.addAttribute("warehouseCount", warehouses.count());
        model.addAttribute("totalUnits", totalUnits);
        model.addAttribute("stockValue", stockValue);
        model.addAttribute("lowStock", lowStock);
        model.addAttribute("recentMovements", movements.findAllByOrderByCreatedAtDesc().stream().limit(5).toList());
        return "dashboard";
    }
}

