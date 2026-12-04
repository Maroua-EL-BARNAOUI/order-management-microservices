package ma.enset.ordermanagement.api.analytics;

import java.math.BigDecimal;
import java.time.Instant;

public record OrderWindowDto(Instant windowStart, Instant windowEnd, long count, BigDecimal total) {}
