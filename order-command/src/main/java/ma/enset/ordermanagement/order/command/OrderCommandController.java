package ma.enset.ordermanagement.order.command;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import ma.enset.ordermanagement.api.order.AbandonOrderCommand;
import ma.enset.ordermanagement.api.order.CreateOrderCommand;
import ma.enset.ordermanagement.api.order.OrderLineRequest;
import ma.enset.ordermanagement.api.order.OrderStatus;
import ma.enset.ordermanagement.api.order.UpdateOrderStatusCommand;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

@RestController
@RequestMapping("/api/command/orders")
public class OrderCommandController {
    private final CommandGateway commandGateway;

    public OrderCommandController(CommandGateway commandGateway) {
        this.commandGateway = commandGateway;
    }

    @PostMapping
    public CompletableFuture<ResponseEntity<CreatedOrder>> create(@RequestBody CreateOrderRequest request) {
        var id = UUID.randomUUID();
        var command = new CreateOrderCommand(id, request.customerId(), request.deliveryAddress(), request.lines());
        return commandGateway.send(command).orTimeout(10, TimeUnit.SECONDS)
                .thenApply(ignored -> ResponseEntity.created(URI.create("/api/query/orders/" + id))
                        .body(new CreatedOrder(id)));
    }

    @PatchMapping("/{id}/status")
    public CompletableFuture<ResponseEntity<Void>> updateStatus(@PathVariable UUID id,
                                                                @Valid @RequestBody UpdateStatusRequest request) {
        return noContent(new UpdateOrderStatusCommand(id, request.status()));
    }

    @PostMapping("/{id}/abandon")
    public CompletableFuture<ResponseEntity<Void>> abandon(@PathVariable UUID id) {
        return noContent(new AbandonOrderCommand(id));
    }

    private CompletableFuture<ResponseEntity<Void>> noContent(Object command) {
        return commandGateway.send(command).orTimeout(10, TimeUnit.SECONDS)
                .thenApply(ignored -> ResponseEntity.noContent().build());
    }

    public record CreateOrderRequest(UUID customerId, String deliveryAddress, List<OrderLineRequest> lines) {}

    public record UpdateStatusRequest(@NotNull OrderStatus status) {}

    public record CreatedOrder(UUID id) {}
}
