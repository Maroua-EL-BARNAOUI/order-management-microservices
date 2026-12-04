package ma.enset.ordermanagement.customer.command;

import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validator;
import ma.enset.ordermanagement.api.customer.CreateCustomerCommand;
import ma.enset.ordermanagement.api.customer.CustomerCreatedEvent;
import ma.enset.ordermanagement.api.customer.CustomerDetails;
import ma.enset.ordermanagement.api.customer.CustomerUpdatedEvent;
import ma.enset.ordermanagement.api.customer.UpdateCustomerCommand;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.spring.stereotype.Aggregate;

import java.util.UUID;

import static org.axonframework.modelling.command.AggregateLifecycle.apply;

@Aggregate
public class CustomerAggregate {
    @AggregateIdentifier
    private UUID id;
    private CustomerDetails details;

    protected CustomerAggregate() {}

    @CommandHandler
    public CustomerAggregate(CreateCustomerCommand command, Validator validator) {
        validate(command, validator);
        apply(new CustomerCreatedEvent(command.id(), command.details()));
    }

    @CommandHandler
    public void handle(UpdateCustomerCommand command, Validator validator) {
        validate(command, validator);
        if (!details.equals(command.details())) {
            apply(new CustomerUpdatedEvent(id, command.details()));
        }
    }

    @EventSourcingHandler
    public void on(CustomerCreatedEvent event) {
        id = event.id();
        details = event.details();
    }

    @EventSourcingHandler
    public void on(CustomerUpdatedEvent event) {
        details = event.details();
    }

    private static void validate(Object command, Validator validator) {
        var violations = validator.validate(command);
        if (!violations.isEmpty()) {
            throw new ConstraintViolationException(violations);
        }
    }
}
