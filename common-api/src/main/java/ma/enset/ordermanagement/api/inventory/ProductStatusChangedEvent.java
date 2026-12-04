package ma.enset.ordermanagement.api.inventory;

import java.util.UUID;

public record ProductStatusChangedEvent(UUID id, ProductStatus status) {}
