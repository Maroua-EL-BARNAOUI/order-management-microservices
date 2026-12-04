package ma.enset.ordermanagement.order.query;

import ma.enset.ordermanagement.api.order.GetAllOrdersQuery;
import ma.enset.ordermanagement.api.order.GetOrderByIdQuery;
import ma.enset.ordermanagement.api.order.GetOrdersByCustomerQuery;
import ma.enset.ordermanagement.api.order.GetOrdersByStatusQuery;
import ma.enset.ordermanagement.api.order.OrderDto;
import ma.enset.ordermanagement.api.order.OrderList;
import ma.enset.ordermanagement.api.order.OrderStatus;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/api/query/orders")
public class OrderQueryController {
    private final QueryGateway queryGateway;

    public OrderQueryController(QueryGateway queryGateway) {
        this.queryGateway = queryGateway;
    }

    @GetMapping
    public CompletableFuture<List<OrderDto>> findAll() {
        return list(new GetAllOrdersQuery());
    }

    @GetMapping("/{id}")
    public CompletableFuture<ResponseEntity<OrderDto>> findById(@PathVariable UUID id) {
        return queryGateway.query(new GetOrderByIdQuery(id), ResponseTypes.optionalInstanceOf(OrderDto.class))
                .thenApply(ResponseEntity::of);
    }

    @GetMapping("/by-customer/{customerId}")
    public CompletableFuture<List<OrderDto>> findByCustomer(@PathVariable UUID customerId) {
        return list(new GetOrdersByCustomerQuery(customerId));
    }

    @GetMapping("/by-status/{status}")
    public CompletableFuture<List<OrderDto>> findByStatus(@PathVariable OrderStatus status) {
        return list(new GetOrdersByStatusQuery(status));
    }

    private CompletableFuture<List<OrderDto>> list(Object query) {
        return queryGateway.query(query, ResponseTypes.instanceOf(OrderList.class)).thenApply(OrderList::orders);
    }
}
