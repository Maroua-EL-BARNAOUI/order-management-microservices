package ma.enset.ordermanagement.customer.query;

import ma.enset.ordermanagement.api.customer.CustomerCreatedEvent;
import ma.enset.ordermanagement.api.customer.CustomerUpdatedEvent;
import org.axonframework.config.ProcessingGroup;
import org.axonframework.eventhandling.EventHandler;
import org.springframework.stereotype.Component;

@Component
@ProcessingGroup("customer-projection")
public class CustomerProjection {
    private final CustomerRepository customers;

    public CustomerProjection(CustomerRepository customers) {
        this.customers = customers;
    }

    @EventHandler
    public void on(CustomerCreatedEvent event) {
        customers.save(new Customer(event.id(), event.details()));
    }

    @EventHandler
    public void on(CustomerUpdatedEvent event) {
        customers.save(new Customer(event.id(), event.details()));
    }
}
