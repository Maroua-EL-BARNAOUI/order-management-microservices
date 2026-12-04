package ma.enset.ordermanagement.api.customer;

import java.util.UUID;

public record CustomerCreatedEvent(UUID id, CustomerDetails details) {}
