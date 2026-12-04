package ma.enset.ordermanagement.api.customer;

import java.util.UUID;

public record CustomerUpdatedEvent(UUID id, CustomerDetails details) {}
