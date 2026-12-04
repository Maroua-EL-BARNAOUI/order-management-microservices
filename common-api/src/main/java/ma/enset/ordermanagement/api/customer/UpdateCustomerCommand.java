package ma.enset.ordermanagement.api.customer;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

import java.util.UUID;

public record UpdateCustomerCommand(
        @TargetAggregateIdentifier @NotNull UUID id,
        @Valid @NotNull CustomerDetails details
) {}
