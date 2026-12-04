package ma.enset.ordermanagement.api.inventory;

import jakarta.validation.constraints.NotNull;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

import java.util.UUID;

public record ChangeProductStatusCommand(@TargetAggregateIdentifier @NotNull UUID id, @NotNull ProductStatus status) {}
