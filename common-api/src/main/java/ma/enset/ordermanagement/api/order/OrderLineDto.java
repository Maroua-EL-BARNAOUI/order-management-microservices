package ma.enset.ordermanagement.api.order;

import java.math.BigDecimal;
import java.util.UUID;

public record OrderLineDto(UUID id, UUID productId, int quantity, BigDecimal unitPrice, BigDecimal discountPercent) {}
