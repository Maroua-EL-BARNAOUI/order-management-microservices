package ma.enset.ordermanagement.inventory.query;

import ma.enset.ordermanagement.api.inventory.CategoryCreatedEvent;
import ma.enset.ordermanagement.api.inventory.ProductCreatedEvent;
import ma.enset.ordermanagement.api.inventory.ProductStatusChangedEvent;
import ma.enset.ordermanagement.api.inventory.ProductStockAdjustedEvent;
import ma.enset.ordermanagement.api.inventory.ProductUpdatedEvent;
import org.axonframework.config.ProcessingGroup;
import org.axonframework.eventhandling.EventHandler;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@ProcessingGroup("inventory-projection")
public class InventoryProjection {
    private final CategoryRepository categories;
    private final ProductRepository products;

    public InventoryProjection(CategoryRepository categories, ProductRepository products) {
        this.categories = categories;
        this.products = products;
    }

    @EventHandler
    public void on(CategoryCreatedEvent event) {
        categories.save(new Category(event.id(), event.details()));
    }

    @EventHandler
    public void on(ProductCreatedEvent event) {
        var category = categories.getReferenceById(event.details().categoryId());
        products.save(new Product(event.id(), event.details(), event.stockQuantity(), event.status(), category));
    }

    @EventHandler
    public void on(ProductUpdatedEvent event) {
        var category = categories.getReferenceById(event.details().categoryId());
        requireProduct(event.id()).updateDetails(event.details(), category);
    }

    @EventHandler
    public void on(ProductStatusChangedEvent event) {
        requireProduct(event.id()).updateStatus(event.status());
    }

    @EventHandler
    public void on(ProductStockAdjustedEvent event) {
        requireProduct(event.id()).updateStock(event.stockQuantity(), event.status());
    }

    private Product requireProduct(UUID id) {
        return products.findById(id)
                .orElseThrow(() -> new IllegalStateException("Missing product projection for " + id));
    }
}
