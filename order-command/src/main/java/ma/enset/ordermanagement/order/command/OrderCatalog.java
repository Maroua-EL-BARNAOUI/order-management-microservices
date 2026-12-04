package ma.enset.ordermanagement.order.command;

import ma.enset.ordermanagement.api.customer.CustomerDto;
import ma.enset.ordermanagement.api.customer.GetCustomerByIdQuery;
import ma.enset.ordermanagement.api.inventory.GetProductByIdQuery;
import ma.enset.ordermanagement.api.inventory.ProductDto;
import org.axonframework.messaging.responsetypes.ResponseType;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

import static ma.enset.ordermanagement.order.command.OrderRuleViolation.Kind.DEPENDENCY_UNAVAILABLE;
import static ma.enset.ordermanagement.order.command.OrderRuleViolation.Kind.INVALID_ORDER;

@Component
public class OrderCatalog {
    private final QueryGateway queries;

    public OrderCatalog(QueryGateway queries) {
        this.queries = queries;
    }

    public Map<UUID, ProductDto> lookup(UUID customerId, Set<UUID> productIds) {
        var customer = await(query(new GetCustomerByIdQuery(customerId),
                ResponseTypes.optionalInstanceOf(CustomerDto.class)));
        if (customer.isEmpty()) {
            throw new OrderRuleViolation(INVALID_ORDER, "Customer does not exist.");
        }

        var pending = new LinkedHashMap<UUID, CompletableFuture<Optional<ProductDto>>>();
        for (var productId : productIds) {
            pending.put(productId, query(new GetProductByIdQuery(productId),
                    ResponseTypes.optionalInstanceOf(ProductDto.class)));
        }
        await(CompletableFuture.allOf(pending.values().toArray(CompletableFuture<?>[]::new)));

        var products = new LinkedHashMap<UUID, ProductDto>();
        pending.forEach((productId, result) -> products.put(productId, result.join().orElseThrow(
                () -> new OrderRuleViolation(INVALID_ORDER, "Product does not exist: " + productId))));
        return products;
    }

    private <T> CompletableFuture<T> query(Object request, ResponseType<T> type) {
        try {
            return queries.query(request, type);
        } catch (RuntimeException exception) {
            throw unavailable(exception);
        }
    }

    private static <T> T await(CompletableFuture<T> result) {
        try {
            return result.get(3, TimeUnit.SECONDS);
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw unavailable(exception);
        } catch (ExecutionException | TimeoutException exception) {
            throw unavailable(exception);
        }
    }

    private static OrderRuleViolation unavailable(Throwable cause) {
        return new OrderRuleViolation(DEPENDENCY_UNAVAILABLE,
                "Customer or inventory lookup is temporarily unavailable.", cause);
    }
}
