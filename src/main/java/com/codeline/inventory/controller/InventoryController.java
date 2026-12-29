package com.codeline.inventory.controller;

import com.codeline.inventory.model.MovementType;
import com.codeline.inventory.repository.*;
import com.codeline.inventory.service.InventoryService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class InventoryController {
    private final InventoryService service;
    private final ProductRepository products;
    private final WarehouseRepository warehouses;
    private final SupplierRepository suppliers;

    public InventoryController(InventoryService service, ProductRepository products,
                               WarehouseRepository warehouses, SupplierRepository suppliers) {
        this.service = service;
        this.products = products;
        this.warehouses = warehouses;
        this.suppliers = suppliers;
    }

    @GetMapping("/inventory")
    public String inventory(@RequestParam(required = false) Long warehouseId, Model model) {
        model.addAttribute("stock", service.getStock(warehouseId));
        model.addAttribute("warehouses", warehouses.findAll());
        model.addAttribute("warehouseId", warehouseId);
        return "inventory";
    }

    @GetMapping("/movements")
    public String movements(Model model) {
        model.addAttribute("products", products.findAll());
        model.addAttribute("warehouses", warehouses.findAll());
        model.addAttribute("suppliers", suppliers.findAll());
        model.addAttribute("movements", service.getMovements());
        return "movements";
    }

    @PostMapping("/movements")
    public String move(@RequestParam Long productId, @RequestParam Long warehouseId,
                       @RequestParam(required = false) Long supplierId, @RequestParam MovementType type,
                       @RequestParam int quantity, @RequestParam(defaultValue = "") String note,
                       RedirectAttributes flash) {
        try {
            service.moveStock(productId, warehouseId, supplierId, type, quantity, note);
            flash.addFlashAttribute("success", "Stock movement saved.");
        } catch (IllegalArgumentException ex) {
            flash.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/movements";
    }
}

