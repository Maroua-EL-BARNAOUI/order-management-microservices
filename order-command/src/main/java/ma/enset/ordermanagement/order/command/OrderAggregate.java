package ma.enset.ordermanagement.order.command;

import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validator;
import ma.enset.ordermanagement.api.inventory.ProductStatus;
import ma.enset.ordermanagement.api.order.AbandonOrderCommand;
import ma.enset.ordermanagement.api.order.CreateOrderCommand;
import ma.enset.ordermanagement.api.order.OrderCreatedEvent;
import ma.enset.ordermanagement.api.order.OrderLineDto;
import ma.enset.ordermanagement.api.order.OrderStatus;
import ma.enset.ordermanagement.api.order.OrderStatusUpdatedEvent;
import ma.enset.ordermanagement.api.order.UpdateOrderStatusCommand;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.spring.stereotype.Aggregate;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.UUID;

import static ma.enset.ordermanagement.api.order.OrderStatus.ABANDONED;
import static ma.enset.ordermanagement.api.order.OrderStatus.ACTIVATED;
import static ma.enset.ordermanagement.api.order.OrderStatus.CREATED;
import static ma.enset.ordermanagement.api.order.OrderStatus.DELIVERED;
import static ma.enset.ordermanagement.api.order.OrderStatus.IN_PREPARATION;
import static ma.enset.ordermanagement.api.order.OrderStatus.SHIPPED;
import static ma.enset.ordermanagement.order.command.OrderRuleViolation.Kind.CONFLICT;
import static org.axonframework.modelling.command.AggregateLifecycle.apply;

@Aggregate(filterEventsByType = true)
public class OrderAggregate {
    private OrderCreatedEvent creation;
    private OrderStatus status;

    protected OrderAggregate() {}

    @AggregateIdentifier
    public UUID id() {
        return creation == null ? null : creation.id();
    }

    @CommandHandler
    public OrderAggregate(CreateOrderCommand command, Validator validator, OrderCatalog catalog, Clock clock) {
        validate(command, validator);

        var quantities = new LinkedHashMap<UUID, Long>();
        for (var line : command.lines()) {
            quantities.merge(line.productId(), (long) line.quantity(), Long::sum);
        }
        var products = catalog.lookup(command.customerId(), quantities.keySet());
        quantities.forEach((productId, quantity) -> {
            var product = products.get(productId);
            if (product.status() != ProductStatus.AVAILABLE) {
                throw new OrderRuleViolation(CONFLICT, "Product is not available: " + productId);
            }
            if (quantity > product.stockQuantity()) {
                throw new OrderRuleViolation(CONFLICT, "Insufficient stock for product: " + productId);
            }
        });

        var lines = command.lines().stream()
                .map(line -> new OrderLineDto(UUID.randomUUID(), line.productId(), line.quantity(),
                        products.get(line.productId()).price(), line.discountPercent()))
                .toList();
        var total = lines.stream()
                .map(OrderAggregate::lineTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);

        apply(new OrderCreatedEvent(command.id(), command.customerId(), clock.instant(),
                command.deliveryAddress(), lines, total));
    }

    @CommandHandler
    public void handle(UpdateOrderStatusCommand command, Validator validator, Clock clock) {
        validate(command, validator);
        var deliveryDate = command.status() == DELIVERED ? LocalDate.now(clock) : null;
        transitionTo(command.status(), deliveryDate);
    }

    @CommandHandler
    public void handle(AbandonOrderCommand command) {
        transitionTo(ABANDONED, null);
    }

    @EventSourcingHandler
    public void on(OrderCreatedEvent event) {
        creation = event;
        status = CREATED;
    }

    @EventSourcingHandler
    public void on(OrderStatusUpdatedEvent event) {
        status = event.status();
    }

    private void transitionTo(OrderStatus target, LocalDate deliveryDate) {
        if (status == target) {
            return;
        }
        var allowed = switch (status) {
            case CREATED -> target == ACTIVATED || target == ABANDONED;
            case ACTIVATED -> target == IN_PREPARATION || target == ABANDONED;
            case IN_PREPARATION -> target == SHIPPED || target == ABANDONED;
            case SHIPPED -> target == DELIVERED;
            case ABANDONED, DELIVERED -> false;
        };
        if (!allowed) {
            throw new OrderRuleViolation(CONFLICT, "Cannot change order status from " + status + " to " + target + ".");
        }
        apply(new OrderStatusUpdatedEvent(id(), target, deliveryDate));
    }

    private static BigDecimal lineTotal(OrderLineDto line) {
        return line.unitPrice().multiply(BigDecimal.valueOf(line.quantity()))
                .multiply(BigDecimal.ONE.subtract(line.discountPercent().movePointLeft(2)));
    }

    private static void validate(Object command, Validator validator) {
        var violations = validator.validate(command);
        if (!violations.isEmpty()) {
            throw new ConstraintViolationException(violations);
        }
    }
}
