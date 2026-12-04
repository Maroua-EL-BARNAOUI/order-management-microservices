package ma.enset.ordermanagement.api.inventory;

import java.util.UUID;

public record ProductCreatedEvent(UUID id, ProductDetails details, int stockQuantity, ProductStatus status) {}
