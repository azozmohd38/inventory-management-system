package com.codeline.inventory.config;

import com.codeline.inventory.model.*;
import com.codeline.inventory.repository.*;
import com.codeline.inventory.service.InventoryService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import java.math.BigDecimal;

@Configuration
public class SampleDataConfig {
    @Bean
    CommandLineRunner sampleData(ProductRepository products, WarehouseRepository warehouses,
                                 SupplierRepository suppliers, InventoryService service) {
        return args -> {
            if (products.count() != 0 || warehouses.count() != 0) return;
            Warehouse main = new Warehouse();
            main.setName("Main Warehouse");
            main.setLocation("Muscat");
            warehouses.save(main);
            Warehouse branch = new Warehouse();
            branch.setName("Branch Warehouse");
            branch.setLocation("Ibri");
            warehouses.save(branch);
            Supplier supplier = new Supplier();
            supplier.setName("Office Supplies Co.");
            supplier.setEmail("supplier@example.com");
            suppliers.save(supplier);
            Product keyboard = product("Keyboard", "KB-001", "Electronics", "8.50", 5);
            Product mouse = product("Mouse", "MS-001", "Electronics", "4.00", 5);
            Product cable = product("USB Cable", "CB-001", "Accessories", "2.50", 10);
            products.save(keyboard);
            products.save(mouse);
            products.save(cable);
            service.moveStock(keyboard.getId(), main.getId(), supplier.getId(), MovementType.IN, 20, "Opening stock");
            service.moveStock(mouse.getId(), main.getId(), supplier.getId(), MovementType.IN, 4, "Opening stock");
            service.moveStock(cable.getId(), branch.getId(), supplier.getId(), MovementType.IN, 30, "Opening stock");
        };
    }
    private Product product(String name, String sku, String category, String price, int minimum) {
        Product product = new Product();
        product.setName(name);
        product.setSku(sku);
        product.setCategory(category);
        product.setPrice(new BigDecimal(price));
        product.setMinimumStock(minimum);
        return product;
    }
}

