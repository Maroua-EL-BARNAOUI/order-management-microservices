package ma.enset.ordermanagement.inventory.command;

import jakarta.validation.ConstraintViolationException;
import org.axonframework.commandhandling.CommandBus;
import org.axonframework.commandhandling.CommandExecutionException;
import org.axonframework.eventsourcing.IncompatibleAggregateException;
import org.axonframework.modelling.command.AggregateNotFoundException;
import org.springframework.beans.factory.SmartInitializingSingleton;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
public class InventoryCommandConfiguration {
    @Bean
    SmartInitializingSingleton inventoryCommandErrorDetails(CommandBus commandBus) {
        return () -> commandBus.registerHandlerInterceptor((unitOfWork, chain) -> {
            try {
                return chain.proceed();
            } catch (AggregateNotFoundException | IncompatibleAggregateException exception) {
                var message = "Inventory item not found.";
                throw new CommandExecutionException(message, exception, new Failure(Kind.NOT_FOUND, message));
            } catch (ConstraintViolationException | InventoryRuleViolation exception) {
                var message = exception.getMessage();
                throw new CommandExecutionException(message, exception, new Failure(Kind.INVALID_REQUEST, message));
            }
        });
    }

    enum Kind {
        NOT_FOUND,
        INVALID_REQUEST
    }

    record Failure(Kind kind, String message) {}
}
