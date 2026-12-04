package ma.enset.ordermanagement.api.order;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record OrderDto(
        UUID id,
        UUID customerId,
        Instant orderDate,
        LocalDate deliveryDate,
        String deliveryAddress,
        OrderStatus status,
        List<OrderLineDto> lines,
        BigDecimal total
) {}
