package ma.enset.ordermanagement.api.inventory;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

import java.util.UUID;

public record UpdateProductCommand(
        @TargetAggregateIdentifier @NotNull UUID id,
        @Valid @NotNull ProductDetails details
) {}
