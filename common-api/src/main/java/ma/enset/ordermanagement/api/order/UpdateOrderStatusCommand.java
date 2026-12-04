package ma.enset.ordermanagement.api.order;

import jakarta.validation.constraints.NotNull;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

import java.util.UUID;

public record UpdateOrderStatusCommand(@TargetAggregateIdentifier @NotNull UUID id, @NotNull OrderStatus status) {}
