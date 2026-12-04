package ma.enset.ordermanagement.customer.query;

import ma.enset.ordermanagement.api.customer.CustomerDto;
import ma.enset.ordermanagement.api.customer.CustomerList;
import ma.enset.ordermanagement.api.customer.GetAllCustomersQuery;
import ma.enset.ordermanagement.api.customer.GetCustomerByIdQuery;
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
@RequestMapping("/api/query/customers")
public class CustomerQueryController {
    private final QueryGateway queryGateway;

    public CustomerQueryController(QueryGateway queryGateway) {
        this.queryGateway = queryGateway;
    }

    @GetMapping
    public CompletableFuture<List<CustomerDto>> findAll() {
        return queryGateway.query(new GetAllCustomersQuery(), ResponseTypes.instanceOf(CustomerList.class))
                .thenApply(CustomerList::customers);
    }

    @GetMapping("/{id}")
    public CompletableFuture<ResponseEntity<CustomerDto>> findById(@PathVariable UUID id) {
        return queryGateway.query(new GetCustomerByIdQuery(id), ResponseTypes.optionalInstanceOf(CustomerDto.class))
                .thenApply(ResponseEntity::of);
    }
}
