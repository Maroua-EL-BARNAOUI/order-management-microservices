package ma.enset.ordermanagement.inventory.command;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import ma.enset.ordermanagement.api.inventory.AdjustProductStockCommand;
import ma.enset.ordermanagement.api.inventory.CategoryDetails;
import ma.enset.ordermanagement.api.inventory.ChangeProductStatusCommand;
import ma.enset.ordermanagement.api.inventory.CreateCategoryCommand;
import ma.enset.ordermanagement.api.inventory.CreateProductCommand;
import ma.enset.ordermanagement.api.inventory.ProductDetails;
import ma.enset.ordermanagement.api.inventory.ProductStatus;
import ma.enset.ordermanagement.api.inventory.UpdateProductCommand;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.net.URI;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

@RestController
@RequestMapping("/api/command")
public class InventoryCommandController {
    private final CommandGateway commandGateway;

    public InventoryCommandController(CommandGateway commandGateway) {
        this.commandGateway = commandGateway;
    }

    @PostMapping("/categories")
    public CompletableFuture<ResponseEntity<CreatedItem>> createCategory(@Valid @RequestBody CategoryDetails details) {
        var id = UUID.randomUUID();
        return created(new CreateCategoryCommand(id, details), id, "/api/query/categories/");
    }

    @PostMapping("/products")
    public CompletableFuture<ResponseEntity<CreatedItem>> createProduct(@RequestBody CreateProductRequest request) {
        var id = UUID.randomUUID();
        var details = new ProductDetails(request.name(), request.price(), request.categoryId());
        var command = new CreateProductCommand(id, details, request.stockQuantity(), request.status());
        return created(command, id, "/api/query/products/");
    }

    @PutMapping("/products/{id}")
    public CompletableFuture<ResponseEntity<Void>> updateProduct(@PathVariable UUID id,
                                                                 @Valid @RequestBody ProductDetails details) {
        return noContent(new UpdateProductCommand(id, details));
    }

    @PatchMapping("/products/{id}/status")
    public CompletableFuture<ResponseEntity<Void>> changeStatus(@PathVariable UUID id,
                                                                 @Valid @RequestBody ChangeStatusRequest request) {
        return noContent(new ChangeProductStatusCommand(id, request.status()));
    }

    @PatchMapping("/products/{id}/stock")
    public CompletableFuture<ResponseEntity<Void>> adjustStock(@PathVariable UUID id,
                                                                @Valid @RequestBody AdjustStockRequest request) {
        return noContent(new AdjustProductStockCommand(id, request.delta()));
    }

    private CompletableFuture<ResponseEntity<CreatedItem>> created(Object command, UUID id, String readPath) {
        return commandGateway.send(command).orTimeout(10, TimeUnit.SECONDS)
                .thenApply(ignored -> ResponseEntity.created(URI.create(readPath + id)).body(new CreatedItem(id)));
    }

    private CompletableFuture<ResponseEntity<Void>> noContent(Object command) {
        return commandGateway.send(command).orTimeout(10, TimeUnit.SECONDS)
                .thenApply(ignored -> ResponseEntity.noContent().build());
    }

    public record CreateProductRequest(String name, BigDecimal price, UUID categoryId, Integer stockQuantity,
                                       ProductStatus status) {}

    public record ChangeStatusRequest(@NotNull ProductStatus status) {}

    public record AdjustStockRequest(@NotNull Integer delta) {}

    public record CreatedItem(UUID id) {}
}
