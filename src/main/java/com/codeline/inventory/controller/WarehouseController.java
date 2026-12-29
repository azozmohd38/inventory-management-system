package com.codeline.inventory.controller;

import com.codeline.inventory.model.Warehouse;
import com.codeline.inventory.repository.WarehouseRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/warehouses")
public class WarehouseController {
    private final WarehouseRepository repository;
    public WarehouseController(WarehouseRepository repository) { this.repository = repository; }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("warehouses", repository.findAll());
        model.addAttribute("warehouse", new Warehouse());
        return "warehouses";
    }

    @PostMapping
    public String add(@ModelAttribute Warehouse warehouse, RedirectAttributes flash) {
        if (warehouse.getName() == null || warehouse.getName().isBlank()
                || warehouse.getLocation() == null || warehouse.getLocation().isBlank()) {
            flash.addFlashAttribute("error", "Name and location are required.");
        } else if (repository.existsByNameIgnoreCase(warehouse.getName().trim())) {
            flash.addFlashAttribute("error", "Warehouse name already exists.");
        } else {
            warehouse.setId(null);
            warehouse.setName(warehouse.getName().trim());
            repository.save(warehouse);
            flash.addFlashAttribute("success", "Warehouse added.");
        }
        return "redirect:/warehouses";
    }
}

