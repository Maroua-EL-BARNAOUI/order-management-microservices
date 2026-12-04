package ma.enset.ordermanagement.api.inventory;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

import java.util.UUID;

public record CreateProductCommand(
        @TargetAggregateIdentifier @NotNull UUID id,
        @Valid @NotNull ProductDetails details,
        @NotNull @PositiveOrZero Integer stockQuantity,
        @NotNull ProductStatus status
) {}
