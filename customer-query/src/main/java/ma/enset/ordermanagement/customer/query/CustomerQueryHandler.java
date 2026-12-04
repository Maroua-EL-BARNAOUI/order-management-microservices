package ma.enset.ordermanagement.customer.query;

import ma.enset.ordermanagement.api.customer.CustomerDto;
import ma.enset.ordermanagement.api.customer.CustomerList;
import ma.enset.ordermanagement.api.customer.GetAllCustomersQuery;
import ma.enset.ordermanagement.api.customer.GetCustomerByIdQuery;
import org.axonframework.queryhandling.QueryHandler;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class CustomerQueryHandler {
    private final CustomerRepository customers;

    public CustomerQueryHandler(CustomerRepository customers) {
        this.customers = customers;
    }

    @QueryHandler
    public CustomerList handle(GetAllCustomersQuery query) {
        var result = customers.findAll(Sort.by("name", "id")).stream().map(Customer::toDto).toList();
        return new CustomerList(result);
    }

    @QueryHandler
    public Optional<CustomerDto> handle(GetCustomerByIdQuery query) {
        return customers.findById(query.id()).map(Customer::toDto);
    }
}
