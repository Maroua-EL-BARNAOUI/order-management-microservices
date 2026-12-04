package ma.enset.ordermanagement.inventory.command;

import org.axonframework.config.Configuration;
import org.axonframework.eventsourcing.IncompatibleAggregateException;
import org.axonframework.modelling.command.AggregateNotFoundException;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class CategoryLookup {
    private final ObjectProvider<Configuration> axon;

    public CategoryLookup(ObjectProvider<Configuration> axon) {
        this.axon = axon;
    }

    public void requireExisting(UUID categoryId) {
        try {
            axon.getObject().repository(CategoryAggregate.class).load(categoryId.toString());
        } catch (AggregateNotFoundException | IncompatibleAggregateException exception) {
            throw new InventoryRuleViolation("Referenced category does not exist.");
        }
    }
}
