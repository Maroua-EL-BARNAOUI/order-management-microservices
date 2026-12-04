package ma.enset.ordermanagement.api.order;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

import java.util.List;
import java.util.UUID;

public record CreateOrderCommand(
        @TargetAggregateIdentifier @NotNull UUID id,
        @NotNull UUID customerId,
        @NotBlank @Size(max = 255) String deliveryAddress,
        @NotEmpty @Valid List<@NotNull OrderLineRequest> lines
) {}
