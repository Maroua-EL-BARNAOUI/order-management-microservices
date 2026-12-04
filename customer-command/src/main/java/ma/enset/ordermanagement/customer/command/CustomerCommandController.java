package ma.enset.ordermanagement.customer.command;

import jakarta.validation.Valid;
import ma.enset.ordermanagement.api.customer.CreateCustomerCommand;
import ma.enset.ordermanagement.api.customer.CustomerDetails;
import ma.enset.ordermanagement.api.customer.UpdateCustomerCommand;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

@RestController
@RequestMapping("/api/command/customers")
public class CustomerCommandController {
    private final CommandGateway commandGateway;

    public CustomerCommandController(CommandGateway commandGateway) {
        this.commandGateway = commandGateway;
    }

    @PostMapping
    public CompletableFuture<ResponseEntity<CreatedCustomer>> create(@Valid @RequestBody CustomerDetails details) {
        var id = UUID.randomUUID();
        return commandGateway.send(new CreateCustomerCommand(id, details))
                .orTimeout(10, TimeUnit.SECONDS)
                .thenApply(ignored -> ResponseEntity.created(URI.create("/api/query/customers/" + id))
                        .body(new CreatedCustomer(id)));
    }

    @PutMapping("/{id}")
    public CompletableFuture<ResponseEntity<Void>> update(@PathVariable UUID id,
                                                          @Valid @RequestBody CustomerDetails details) {
        return commandGateway.send(new UpdateCustomerCommand(id, details))
                .orTimeout(10, TimeUnit.SECONDS)
                .thenApply(ignored -> ResponseEntity.noContent().build());
    }

    public record CreatedCustomer(UUID id) {}
}
