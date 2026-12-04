package ma.enset.ordermanagement.api.inventory;

import jakarta.validation.constraints.NotNull;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

import java.util.UUID;

public record AdjustProductStockCommand(@TargetAggregateIdentifier @NotNull UUID id, @NotNull Integer delta) {}
