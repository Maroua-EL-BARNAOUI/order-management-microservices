package ma.enset.ordermanagement.customer.command;

import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validation;
import jakarta.validation.ValidatorFactory;
import ma.enset.ordermanagement.api.customer.CreateCustomerCommand;
import ma.enset.ordermanagement.api.customer.CustomerCreatedEvent;
import ma.enset.ordermanagement.api.customer.CustomerDetails;
import ma.enset.ordermanagement.api.customer.CustomerUpdatedEvent;
import ma.enset.ordermanagement.api.customer.UpdateCustomerCommand;
import org.axonframework.test.aggregate.AggregateTestFixture;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.UUID;

class CustomerAggregateTest {
    private static final ValidatorFactory VALIDATOR_FACTORY = Validation.buildDefaultValidatorFactory();
    private static final CustomerDetails ORIGINAL =
            new CustomerDetails("Sample Customer", "10 Main Street", "sample@example.test", "+212555010100");
    private static final CustomerDetails UPDATED =
            new CustomerDetails("Sample Customer Updated", "20 Main Street", "updated@example.test", "+212555010101");

    private final UUID id = UUID.randomUUID();
    private AggregateTestFixture<CustomerAggregate> fixture;

    @BeforeEach
    void setUp() {
        fixture = new AggregateTestFixture<>(CustomerAggregate.class);
        fixture.registerInjectableResource(VALIDATOR_FACTORY.getValidator());
    }

    @AfterAll
    static void releaseValidatorFactory() {
        VALIDATOR_FACTORY.close();
    }

    @Test
    void createsCustomer() {
        fixture.givenNoPriorActivity()
                .when(new CreateCustomerCommand(id, ORIGINAL))
                .expectSuccessfulHandlerExecution()
                .expectEvents(new CustomerCreatedEvent(id, ORIGINAL));
    }

    @Test
    void rejectsBlankNameOnCreate() {
        var invalid = new CustomerDetails("  ", null, ORIGINAL.email(), null);
        fixture.givenNoPriorActivity()
                .when(new CreateCustomerCommand(id, invalid))
                .expectException(ConstraintViolationException.class)
                .expectNoEvents();
    }

    @Test
    void updatesCustomerFromSourcedState() {
        fixture.given(new CustomerCreatedEvent(id, ORIGINAL))
                .when(new UpdateCustomerCommand(id, UPDATED))
                .expectSuccessfulHandlerExecution()
                .expectEvents(new CustomerUpdatedEvent(id, UPDATED));
    }

    @Test
    void rejectsInvalidEmailOnUpdate() {
        var invalid = new CustomerDetails(ORIGINAL.name(), null, "invalid-email", null);
        fixture.given(new CustomerCreatedEvent(id, ORIGINAL))
                .when(new UpdateCustomerCommand(id, invalid))
                .expectException(ConstraintViolationException.class)
                .expectNoEvents();
    }

    @Test
    void ignoresUpdateThatMatchesReplayedState() {
        fixture.given(new CustomerCreatedEvent(id, ORIGINAL), new CustomerUpdatedEvent(id, UPDATED))
                .when(new UpdateCustomerCommand(id, UPDATED))
                .expectSuccessfulHandlerExecution()
                .expectNoEvents();
    }
}
