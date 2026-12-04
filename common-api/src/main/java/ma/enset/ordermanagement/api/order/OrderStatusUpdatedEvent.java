package ma.enset.ordermanagement.api.order;

import java.time.LocalDate;
import java.util.UUID;

public record OrderStatusUpdatedEvent(UUID id, OrderStatus status, LocalDate deliveryDate) {}
