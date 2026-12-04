package ma.enset.ordermanagement.inventory.command;

import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validation;
import jakarta.validation.ValidatorFactory;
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
import org.axonframework.test.aggregate.AggregateTestFixture;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;
import java.util.UUID;

import static ma.enset.ordermanagement.api.inventory.ProductStatus.AVAILABLE;
import static ma.enset.ordermanagement.api.inventory.ProductStatus.DISCONTINUED;
import static ma.enset.ordermanagement.api.inventory.ProductStatus.IN_PRODUCTION;
import static ma.enset.ordermanagement.api.inventory.ProductStatus.OUT_OF_STOCK;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class ProductAggregateTest {
    private static final ValidatorFactory VALIDATOR_FACTORY = Validation.buildDefaultValidatorFactory();

    private final UUID id = UUID.randomUUID();
    private final ProductDetails details = new ProductDetails("Headphones", new BigDecimal("125.50"), UUID.randomUUID());
    private AggregateTestFixture<ProductAggregate> fixture;
    private CategoryLookup categories;

    @BeforeEach
    void setUp() {
        fixture = new AggregateTestFixture<>(ProductAggregate.class);
        categories = mock(CategoryLookup.class);
        fixture.registerInjectableResource(VALIDATOR_FACTORY.getValidator());
        fixture.registerInjectableResource(categories);
    }

    @AfterAll
    static void releaseValidatorFactory() {
        VALIDATOR_FACTORY.close();
    }

    @Test
    void createsProductWithExistingCategory() {
        fixture.givenNoPriorActivity()
                .when(new CreateProductCommand(id, details, 5, AVAILABLE))
                .expectSuccessfulHandlerExecution()
                .expectEvents(created(5, AVAILABLE));
        verify(categories).requireExisting(details.categoryId());
    }

    @Test
    void createsOutOfStockProductWithZeroStock() {
        fixture.givenNoPriorActivity()
                .when(new CreateProductCommand(id, details, 0, AVAILABLE))
                .expectSuccessfulHandlerExecution()
                .expectEvents(created(0, OUT_OF_STOCK));
    }

    @ParameterizedTest
    @ValueSource(strings = {"0", "-0.01", "1.001"})
    void rejectsAnInvalidPrice(String price) {
        var invalid = new ProductDetails(details.name(), new BigDecimal(price), details.categoryId());
        fixture.givenNoPriorActivity()
                .when(new CreateProductCommand(id, invalid, 5, AVAILABLE))
                .expectException(ConstraintViolationException.class)
                .expectNoEvents();
    }

    @Test
    void rejectsNegativeInitialStock() {
        fixture.givenNoPriorActivity()
                .when(new CreateProductCommand(id, details, -1, AVAILABLE))
                .expectException(ConstraintViolationException.class)
                .expectNoEvents();
    }

    @Test
    void rejectsAReferenceToAnUnknownCategory() {
        doThrow(new InventoryRuleViolation("Referenced category does not exist."))
                .when(categories).requireExisting(details.categoryId());
        fixture.givenNoPriorActivity()
                .when(new CreateProductCommand(id, details, 1, AVAILABLE))
                .expectException(InventoryRuleViolation.class)
                .expectNoEvents();
    }

    @Test
    void updatesDetailsAndChecksTheNewCategory() {
        var updated = new ProductDetails("Studio headphones", new BigDecimal("129.00"), UUID.randomUUID());
        fixture.given(created(5, AVAILABLE))
                .when(new UpdateProductCommand(id, updated))
                .expectSuccessfulHandlerExecution()
                .expectEvents(new ProductUpdatedEvent(id, updated));
        verify(categories).requireExisting(updated.categoryId());
    }

    @Test
    void depletesStockAndChangesStatusInTheSameEvent() {
        fixture.given(created(5, AVAILABLE))
                .when(new AdjustProductStockCommand(id, -5))
                .expectSuccessfulHandlerExecution()
                .expectEvents(new ProductStockAdjustedEvent(id, 0, OUT_OF_STOCK));
    }

    @Test
    void replenishesAnOutOfStockProduct() {
        fixture.given(created(5, AVAILABLE), new ProductStockAdjustedEvent(id, 0, OUT_OF_STOCK))
                .when(new AdjustProductStockCommand(id, 3))
                .expectSuccessfulHandlerExecution()
                .expectEvents(new ProductStockAdjustedEvent(id, 3, AVAILABLE));
    }

    @Test
    void rejectsAnAdjustmentThatWouldMakeStockNegative() {
        fixture.given(created(5, AVAILABLE))
                .when(new AdjustProductStockCommand(id, -6))
                .expectException(InventoryRuleViolation.class)
                .expectNoEvents();
    }

    @Test
    void rejectsAnAdjustmentThatWouldOverflowStock() {
        fixture.given(created(Integer.MAX_VALUE, AVAILABLE))
                .when(new AdjustProductStockCommand(id, 1))
                .expectException(InventoryRuleViolation.class)
                .expectNoEvents();
    }

    @Test
    void allowsAdministrativeStatusChanges() {
        fixture.given(created(5, IN_PRODUCTION))
                .when(new ChangeProductStatusCommand(id, DISCONTINUED))
                .expectSuccessfulHandlerExecution()
                .expectEvents(new ProductStatusChangedEvent(id, DISCONTINUED));
    }

    @Test
    void rejectsAvailabilityWhenStockIsZero() {
        fixture.given(created(0, OUT_OF_STOCK))
                .when(new ChangeProductStatusCommand(id, AVAILABLE))
                .expectException(InventoryRuleViolation.class)
                .expectNoEvents();
    }

    private ProductCreatedEvent created(int stock, ProductStatus status) {
        return new ProductCreatedEvent(id, details, stock, status);
    }
}
