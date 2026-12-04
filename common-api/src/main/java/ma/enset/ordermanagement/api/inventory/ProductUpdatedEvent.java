package ma.enset.ordermanagement.api.inventory;

import java.util.UUID;

public record ProductUpdatedEvent(UUID id, ProductDetails details) {}
