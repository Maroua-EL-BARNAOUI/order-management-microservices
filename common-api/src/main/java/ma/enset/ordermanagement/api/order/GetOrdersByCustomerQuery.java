package ma.enset.ordermanagement.api.order;

import java.util.UUID;

public record GetOrdersByCustomerQuery(UUID customerId) {}
