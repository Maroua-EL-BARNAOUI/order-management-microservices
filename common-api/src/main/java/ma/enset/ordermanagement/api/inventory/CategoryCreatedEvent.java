package ma.enset.ordermanagement.api.inventory;

import java.util.UUID;

public record CategoryCreatedEvent(UUID id, CategoryDetails details) {}
