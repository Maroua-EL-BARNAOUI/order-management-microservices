package ma.enset.ordermanagement.order.command;

import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validation;
import jakarta.validation.ValidatorFactory;
import ma.enset.ordermanagement.api.inventory.ProductDto;
import ma.enset.ordermanagement.api.inventory.ProductStatus;
import ma.enset.ordermanagement.api.order.AbandonOrderCommand;
import ma.enset.ordermanagement.api.order.CreateOrderCommand;
import ma.enset.ordermanagement.api.order.OrderCreatedEvent;
import ma.enset.ordermanagement.api.order.OrderLineDto;
import ma.enset.ordermanagement.api.order.OrderLineRequest;
import ma.enset.ordermanagement.api.order.OrderStatusUpdatedEvent;
import ma.enset.ordermanagement.api.order.UpdateOrderStatusCommand;
import org.axonframework.eventhandling.EventMessage;
import org.axonframework.test.aggregate.AggregateTestFixture;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import static ma.enset.ordermanagement.api.order.OrderStatus.ABANDONED;
import static ma.enset.ordermanagement.api.order.OrderStatus.ACTIVATED;
import static ma.enset.ordermanagement.api.order.OrderStatus.DELIVERED;
import static ma.enset.ordermanagement.api.order.OrderStatus.IN_PREPARATION;
import static ma.enset.ordermanagement.api.order.OrderStatus.SHIPPED;
import static org.axonframework.test.matchers.Matchers.matches;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class OrderAggregateTest {
    private static final ValidatorFactory VALIDATOR_FACTORY = Validation.buildDefaultValidatorFactory();
    private static final Instant NOW = Instant.parse("2026-01-15T10:30:00Z");
    private static final Clock CLOCK = Clock.fixed(NOW, ZoneOffset.UTC);
    private static final String DELIVERY_ADDRESS = "12 Main Street";

    private final UUID id = UUID.randomUUID();
    private final UUID customerId = UUID.randomUUID();
    private final UUID firstProduct = UUID.randomUUID();
    private final UUID secondProduct = UUID.randomUUID();
    private final UUID category = UUID.randomUUID();
    private AggregateTestFixture<OrderAggregate> fixture;
    private OrderCatalog catalog;

    @BeforeEach
    void setUp() {
        fixture = new AggregateTestFixture<>(OrderAggregate.class);
        catalog = mock(OrderCatalog.class);
        fixture.registerInjectableResource(VALIDATOR_FACTORY.getValidator());
        fixture.registerInjectableResource(catalog);
        fixture.registerInjectableResource(CLOCK);
    }

    @AfterAll
    static void releaseValidatorFactory() {
        VALIDATOR_FACTORY.close();
    }

    @Test
    void pricesOrderLinesFromInventoryAndAppliesDiscounts() {
        when(catalog.lookup(customerId, Set.of(firstProduct, secondProduct))).thenReturn(Map.of(
                firstProduct, product(firstProduct, "149.25", 3, ProductStatus.AVAILABLE),
                secondProduct, product(secondProduct, "10.25", 9, ProductStatus.AVAILABLE)));

        fixture.givenNoPriorActivity()
                .when(create(line(firstProduct, 2, "10"), line(secondProduct, 1, "0")))
                .expectSuccessfulHandlerExecution()
                .expectEventsMatching(matches(events -> {
                    if (events.size() != 1 || !(events.getFirst() instanceof EventMessage<?> message)
                            || !(message.getPayload() instanceof OrderCreatedEvent event)) {
                        return false;
                    }
                    return id.equals(event.id()) && customerId.equals(event.customerId())
                            && NOW.equals(event.orderDate()) && DELIVERY_ADDRESS.equals(event.deliveryAddress())
                            && new BigDecimal("278.90").equals(event.total()) && event.lines().size() == 2
                            && event.lines().getFirst().id() != null
                            && event.lines().getLast().id() != null
                            && !event.lines().getFirst().id().equals(event.lines().getLast().id())
                            && firstProduct.equals(event.lines().getFirst().productId())
                            && new BigDecimal("149.25").equals(event.lines().getFirst().unitPrice());
                }));
    }

    @Test
    void roundsTheTotalOnceAfterSummingAllDiscountedLines() {
        when(catalog.lookup(customerId, Set.of(firstProduct))).thenReturn(Map.of(
                firstProduct, product(firstProduct, "0.01", 2, ProductStatus.AVAILABLE)));

        fixture.givenNoPriorActivity()
                .when(create(line(firstProduct, 1, "50"), line(firstProduct, 1, "50")))
                .expectSuccessfulHandlerExecution()
                .expectEventsMatching(matches(events -> events.size() == 1
                        && events.getFirst() instanceof EventMessage<?> message
                        && message.getPayload() instanceof OrderCreatedEvent event
                        && new BigDecimal("0.01").equals(event.total())));
    }

    @Test
    void rejectsAnEmptyOrderBeforeQueryingTheCatalog() {
        fixture.givenNoPriorActivity()
                .when(create())
                .expectException(ConstraintViolationException.class)
                .expectNoEvents();
        verifyNoInteractions(catalog);
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1})
    void rejectsNonPositiveQuantities(int quantity) {
        fixture.givenNoPriorActivity()
                .when(create(line(firstProduct, quantity, "0")))
                .expectException(ConstraintViolationException.class)
                .expectNoEvents();
        verifyNoInteractions(catalog);
    }

    @ParameterizedTest
    @ValueSource(strings = {"-0.01", "100.01"})
    void rejectsDiscountsOutsideThePercentageRange(String discount) {
        fixture.givenNoPriorActivity()
                .when(create(line(firstProduct, 1, discount)))
                .expectException(ConstraintViolationException.class)
                .expectNoEvents();
        verifyNoInteractions(catalog);
    }

    @Test
    void combinesQuantitiesOfRepeatedProductsWhenCheckingStock() {
        when(catalog.lookup(customerId, Set.of(firstProduct))).thenReturn(Map.of(
                firstProduct, product(firstProduct, "12.00", 3, ProductStatus.AVAILABLE)));

        fixture.givenNoPriorActivity()
                .when(create(line(firstProduct, 2, "0"), line(firstProduct, 2, "10")))
                .expectException(OrderRuleViolation.class)
                .expectExceptionMessage("Insufficient stock for product: " + firstProduct)
                .expectNoEvents();
    }

    @Test
    void rejectsProductsThatAreNotAvailable() {
        when(catalog.lookup(customerId, Set.of(firstProduct))).thenReturn(Map.of(
                firstProduct, product(firstProduct, "12.00", 3, ProductStatus.DISCONTINUED)));

        fixture.givenNoPriorActivity()
                .when(create(line(firstProduct, 1, "0")))
                .expectException(OrderRuleViolation.class)
                .expectExceptionMessage("Product is not available: " + firstProduct)
                .expectNoEvents();
    }

    @Test
    void activatesACreatedOrder() {
        fixture.given(created())
                .when(new UpdateOrderStatusCommand(id, ACTIVATED))
                .expectSuccessfulHandlerExecution()
                .expectEvents(new OrderStatusUpdatedEvent(id, ACTIVATED, null));
    }

    @Test
    void abandonsAnOrderInPreparation() {
        fixture.given(created(), new OrderStatusUpdatedEvent(id, ACTIVATED, null),
                        new OrderStatusUpdatedEvent(id, IN_PREPARATION, null))
                .when(new AbandonOrderCommand(id))
                .expectSuccessfulHandlerExecution()
                .expectEvents(new OrderStatusUpdatedEvent(id, ABANDONED, null));
    }

    @Test
    void recordsTheActualDeliveryDateForAShippedOrder() {
        fixture.given(created(), new OrderStatusUpdatedEvent(id, ACTIVATED, null),
                        new OrderStatusUpdatedEvent(id, IN_PREPARATION, null),
                        new OrderStatusUpdatedEvent(id, SHIPPED, null))
                .when(new UpdateOrderStatusCommand(id, DELIVERED))
                .expectSuccessfulHandlerExecution()
                .expectEvents(new OrderStatusUpdatedEvent(id, DELIVERED, LocalDate.of(2026, 1, 15)));
    }

    @Test
    void refusesToDeliverAnAbandonedOrder() {
        fixture.given(created(), new OrderStatusUpdatedEvent(id, ABANDONED, null))
                .when(new UpdateOrderStatusCommand(id, DELIVERED))
                .expectException(OrderRuleViolation.class)
                .expectNoEvents();
    }

    @Test
    void doesNotDuplicateASuccessfulStatusChange() {
        fixture.given(created(), new OrderStatusUpdatedEvent(id, ACTIVATED, null))
                .when(new UpdateOrderStatusCommand(id, ACTIVATED))
                .expectSuccessfulHandlerExecution()
                .expectNoEvents();
    }

    private CreateOrderCommand create(OrderLineRequest... lines) {
        return new CreateOrderCommand(id, customerId, DELIVERY_ADDRESS, List.of(lines));
    }

    private OrderCreatedEvent created() {
        return new OrderCreatedEvent(id, customerId, NOW, DELIVERY_ADDRESS,
                List.of(new OrderLineDto(UUID.randomUUID(), firstProduct, 1, new BigDecimal("12.00"), BigDecimal.ZERO)),
                new BigDecimal("12.00"));
    }

    private ProductDto product(UUID productId, String price, int stock, ProductStatus status) {
        return new ProductDto(productId, "Test Product", new BigDecimal(price), stock, status, category);
    }

    private static OrderLineRequest line(UUID productId, int quantity, String discount) {
        return new OrderLineRequest(productId, quantity, new BigDecimal(discount));
    }
}
