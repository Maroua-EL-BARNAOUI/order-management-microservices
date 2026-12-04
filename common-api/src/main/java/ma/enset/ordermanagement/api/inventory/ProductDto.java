package ma.enset.ordermanagement.api.inventory;

import java.math.BigDecimal;
import java.util.UUID;

public record ProductDto(UUID id, String name, BigDecimal price, int stockQuantity, ProductStatus status, UUID categoryId) {}
