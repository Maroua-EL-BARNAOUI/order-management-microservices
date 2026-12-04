package ma.enset.ordermanagement.inventory.command;

import jakarta.validation.Validator;
import ma.enset.ordermanagement.api.inventory.AdjustProductStockCommand;
import ma.enset.ordermanagement.api.inventory.ChangeProductStatusCommand;
import ma.enset.ordermanagement.api.inventory.CreateProductCommand;
import ma.enset.ordermanagement.api.inventory.ProductCreatedEvent;
import ma.enset.ordermanagement.api.inventory.ProductDetails;
import ma.enset.ordermanagement.api.inventory.ProductStatus;
import ma.enset.ordermanagement.api.inventory.ProductStatusChangedEvent;
import ma.enset.ordermanagement.api.inventory.ProductStockAdjustedEvent;
import ma.enset.ordermanagement.api.inventory.ProductUpdatedEvent;
import ma.enset.ordermanagement.api.inventory.UpdateProductCommand;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.spring.stereotype.Aggregate;

import java.util.UUID;

import static ma.enset.ordermanagement.api.inventory.ProductStatus.AVAILABLE;
import static ma.enset.ordermanagement.api.inventory.ProductStatus.OUT_OF_STOCK;
import static org.axonframework.modelling.command.AggregateLifecycle.apply;

@Aggregate(filterEventsByType = true)
public class ProductAggregate {
    @AggregateIdentifier
    private UUID id;
    private ProductDetails details;
    private int stockQuantity;
    private ProductStatus status;

    protected ProductAggregate() {}

    @CommandHandler
    public ProductAggregate(CreateProductCommand command, Validator validator, CategoryLookup categories) {
        InventoryValidation.validate(command, validator);
        var initialStatus = command.stockQuantity() == 0 ? OUT_OF_STOCK : command.status();
        validateStatus(initialStatus, command.stockQuantity());
        categories.requireExisting(command.details().categoryId());
        apply(new ProductCreatedEvent(command.id(), command.details(), command.stockQuantity(), initialStatus));
    }

    @CommandHandler
    public void handle(UpdateProductCommand command, Validator validator, CategoryLookup categories) {
        InventoryValidation.validate(command, validator);
        if (!details.equals(command.details())) {
            categories.requireExisting(command.details().categoryId());
            apply(new ProductUpdatedEvent(id, command.details()));
        }
    }

    @CommandHandler
    public void handle(ChangeProductStatusCommand command, Validator validator) {
        InventoryValidation.validate(command, validator);
        validateStatus(command.status(), stockQuantity);
        if (status != command.status()) {
            apply(new ProductStatusChangedEvent(id, command.status()));
        }
    }

    @CommandHandler
    public void handle(AdjustProductStockCommand command, Validator validator) {
        InventoryValidation.validate(command, validator);
        var adjusted = (long) stockQuantity + command.delta();
        if (adjusted < 0 || adjusted > Integer.MAX_VALUE) {
            throw new InventoryRuleViolation("Stock must remain between 0 and " + Integer.MAX_VALUE + ".");
        }
        if (adjusted == stockQuantity) {
            return;
        }

        var updatedStatus = status;
        if (adjusted == 0) {
            updatedStatus = OUT_OF_STOCK;
        } else if (status == OUT_OF_STOCK) {
            updatedStatus = AVAILABLE;
        }
        apply(new ProductStockAdjustedEvent(id, (int) adjusted, updatedStatus));
    }

    @EventSourcingHandler
    public void on(ProductCreatedEvent event) {
        id = event.id();
        details = event.details();
        stockQuantity = event.stockQuantity();
        status = event.status();
    }

    @EventSourcingHandler
    public void on(ProductUpdatedEvent event) {
        details = event.details();
    }

    @EventSourcingHandler
    public void on(ProductStatusChangedEvent event) {
        status = event.status();
    }

    @EventSourcingHandler
    public void on(ProductStockAdjustedEvent event) {
        stockQuantity = event.stockQuantity();
        status = event.status();
    }

    private static void validateStatus(ProductStatus status, int stockQuantity) {
        if (status == AVAILABLE && stockQuantity == 0) {
            throw new InventoryRuleViolation("Available products must have positive stock.");
        }
        if (status == OUT_OF_STOCK && stockQuantity > 0) {
            throw new InventoryRuleViolation("A product with positive stock cannot be out of stock.");
        }
    }
}
