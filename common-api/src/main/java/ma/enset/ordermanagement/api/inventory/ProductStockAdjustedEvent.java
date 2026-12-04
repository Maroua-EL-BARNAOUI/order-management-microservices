package ma.enset.ordermanagement.api.inventory;

import java.util.UUID;

public record ProductStockAdjustedEvent(UUID id, int stockQuantity, ProductStatus status) {}
