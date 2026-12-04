package ma.enset.ordermanagement.inventory.command;

import jakarta.validation.Validator;
import ma.enset.ordermanagement.api.inventory.CategoryCreatedEvent;
import ma.enset.ordermanagement.api.inventory.CreateCategoryCommand;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.spring.stereotype.Aggregate;

import java.util.UUID;

import static org.axonframework.modelling.command.AggregateLifecycle.apply;

@Aggregate(filterEventsByType = true)
public class CategoryAggregate {
    @AggregateIdentifier
    private UUID id;

    protected CategoryAggregate() {}

    @CommandHandler
    public CategoryAggregate(CreateCategoryCommand command, Validator validator) {
        InventoryValidation.validate(command, validator);
        apply(new CategoryCreatedEvent(command.id(), command.details()));
    }

    @EventSourcingHandler
    public void on(CategoryCreatedEvent event) {
        id = event.id();
    }
}
