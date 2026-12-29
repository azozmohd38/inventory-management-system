package com.codeline.inventory.controller;

import com.codeline.inventory.model.Supplier;
import com.codeline.inventory.repository.SupplierRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/suppliers")
public class SupplierController {
    private final SupplierRepository repository;
    public SupplierController(SupplierRepository repository) { this.repository = repository; }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("suppliers", repository.findAll());
        model.addAttribute("supplier", new Supplier());
        return "suppliers";
    }

    @PostMapping
    public String add(@ModelAttribute Supplier supplier, RedirectAttributes flash) {
        if (supplier.getName() == null || supplier.getName().isBlank()) {
            flash.addFlashAttribute("error", "Supplier name is required.");
        } else {
            supplier.setId(null);
            repository.save(supplier);
            flash.addFlashAttribute("success", "Supplier added.");
        }
        return "redirect:/suppliers";
    }
}

