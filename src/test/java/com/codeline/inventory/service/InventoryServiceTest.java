package com.codeline.inventory.service;

import com.codeline.inventory.model.*;
import com.codeline.inventory.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class InventoryServiceTest {
    private InventoryService service;
    private InventoryRepository inventory;
    private StockMovementRepository movements;
    private Inventory item;

    @BeforeEach
    void setup() {
        ProductRepository products = mock(ProductRepository.class);
        WarehouseRepository warehouses = mock(WarehouseRepository.class);
        SupplierRepository suppliers = mock(SupplierRepository.class);
        inventory = mock(InventoryRepository.class);
        movements = mock(StockMovementRepository.class);
        Product product = new Product();
        Warehouse warehouse = new Warehouse();
        item = new Inventory();
        item.setProduct(product);
        item.setWarehouse(warehouse);
        item.setQuantity(20);
        when(products.findById(1L)).thenReturn(Optional.of(product));
        when(warehouses.findLockedById(1L)).thenReturn(Optional.of(warehouse));
        when(inventory.findByProductIdAndWarehouseId(1L, 1L)).thenReturn(Optional.of(item));
        service = new InventoryService(products, warehouses, suppliers, inventory, movements);
    }

    @Test
    void incomingStockIncreasesQuantity() {
        service.moveStock(1L, 1L, null, MovementType.IN, 10, "");
        assertEquals(30, item.getQuantity());
        verify(movements).save(any(StockMovement.class));
    }

    @Test
    void outgoingStockDecreasesQuantity() {
        service.moveStock(1L, 1L, null, MovementType.OUT, 5, "");
        assertEquals(15, item.getQuantity());
    }

    @Test
    void outgoingStockCannotExceedAvailableQuantity() {
        assertThrows(IllegalArgumentException.class,
                () -> service.moveStock(1L, 1L, null, MovementType.OUT, 21, ""));
        assertEquals(20, item.getQuantity());
        verifyNoInteractions(movements);
    }

    @Test
    void quantityMustBePositive() {
        assertThrows(IllegalArgumentException.class,
                () -> service.moveStock(1L, 1L, null, MovementType.IN, 0, ""));
        verifyNoInteractions(movements);
    }
}
