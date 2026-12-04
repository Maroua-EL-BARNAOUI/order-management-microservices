package ma.enset.ordermanagement.inventory.command;

import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validation;
import jakarta.validation.ValidatorFactory;
import ma.enset.ordermanagement.api.inventory.CategoryCreatedEvent;
import ma.enset.ordermanagement.api.inventory.CategoryDetails;
import ma.enset.ordermanagement.api.inventory.CreateCategoryCommand;
import org.axonframework.test.aggregate.AggregateTestFixture;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.UUID;

class CategoryAggregateTest {
    private static final ValidatorFactory VALIDATOR_FACTORY = Validation.buildDefaultValidatorFactory();

    private final UUID id = UUID.randomUUID();
    private AggregateTestFixture<CategoryAggregate> fixture;

    @BeforeEach
    void setUp() {
        fixture = new AggregateTestFixture<>(CategoryAggregate.class);
        fixture.registerInjectableResource(VALIDATOR_FACTORY.getValidator());
    }

    @AfterAll
    static void releaseValidatorFactory() {
        VALIDATOR_FACTORY.close();
    }

    @Test
    void createsCategory() {
        var details = new CategoryDetails("Audio", "Audio equipment");
        fixture.givenNoPriorActivity()
                .when(new CreateCategoryCommand(id, details))
                .expectSuccessfulHandlerExecution()
                .expectEvents(new CategoryCreatedEvent(id, details));
    }

    @Test
    void refusesBlankCategoryName() {
        fixture.givenNoPriorActivity()
                .when(new CreateCategoryCommand(id, new CategoryDetails("  ", null)))
                .expectException(ConstraintViolationException.class)
                .expectNoEvents();
    }
}
