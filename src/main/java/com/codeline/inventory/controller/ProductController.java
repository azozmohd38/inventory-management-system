package com.codeline.inventory.controller;

import com.codeline.inventory.model.Product;
import com.codeline.inventory.service.ProductService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/products")
public class ProductController {
    private final ProductService service;

    public ProductController(ProductService service) { this.service = service; }

    @GetMapping
    public String list(@RequestParam(defaultValue = "") String keyword, Model model) {
        model.addAttribute("products", service.search(keyword));
        model.addAttribute("keyword", keyword);
        model.addAttribute("product", new Product());
        return "products";
    }

    @GetMapping("/{id}/edit")
    public String edit(@PathVariable Long id, Model model) {
        model.addAttribute("products", service.search(""));
        model.addAttribute("keyword", "");
        model.addAttribute("product", service.getById(id));
        return "products";
    }

    @PostMapping
    public String save(@ModelAttribute Product product, RedirectAttributes flash) {
        try {
            service.save(product);
            flash.addFlashAttribute("success", "Product saved.");
        } catch (IllegalArgumentException ex) {
            flash.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/products";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes flash) {
        try {
            service.delete(id);
            flash.addFlashAttribute("success", "Product deleted.");
        } catch (IllegalArgumentException ex) {
            flash.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/products";
    }
}

