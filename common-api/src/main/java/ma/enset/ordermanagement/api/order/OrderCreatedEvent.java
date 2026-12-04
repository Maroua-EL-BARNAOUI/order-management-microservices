package ma.enset.ordermanagement.api.order;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record OrderCreatedEvent(
        UUID id,
        UUID customerId,
        Instant orderDate,
        String deliveryAddress,
        List<OrderLineDto> lines,
        BigDecimal total
) {}
