package ma.enset.ordermanagement.api.analytics;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record OrderCreatedMessage(UUID id, Instant orderDate, BigDecimal total) {}
