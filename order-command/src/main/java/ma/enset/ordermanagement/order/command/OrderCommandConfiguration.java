package ma.enset.ordermanagement.order.command;

import jakarta.validation.ConstraintViolationException;
import org.axonframework.commandhandling.CommandBus;
import org.axonframework.commandhandling.CommandExecutionException;
import org.axonframework.eventsourcing.IncompatibleAggregateException;
import org.axonframework.modelling.command.AggregateNotFoundException;
import org.springframework.beans.factory.SmartInitializingSingleton;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

import static ma.enset.ordermanagement.order.command.OrderRuleViolation.Kind.INVALID_ORDER;
import static ma.enset.ordermanagement.order.command.OrderRuleViolation.Kind.NOT_FOUND;

@Configuration(proxyBeanMethods = false)
public class OrderCommandConfiguration {
    @Bean
    Clock orderClock() {
        return Clock.systemUTC();
    }

    @Bean
    SmartInitializingSingleton orderCommandErrorDetails(CommandBus commandBus) {
        return () -> commandBus.registerHandlerInterceptor((unitOfWork, chain) -> {
            try {
                return chain.proceed();
            } catch (AggregateNotFoundException | IncompatibleAggregateException exception) {
                throw failure(NOT_FOUND, "Order not found.", exception);
            } catch (ConstraintViolationException exception) {
                throw failure(INVALID_ORDER, exception.getMessage(), exception);
            } catch (OrderRuleViolation exception) {
                throw failure(exception.kind(), exception.getMessage(), exception);
            }
        });
    }

    private static CommandExecutionException failure(OrderRuleViolation.Kind kind, String message, Throwable cause) {
        return new CommandExecutionException(message, cause, new Failure(kind, message));
    }

    record Failure(OrderRuleViolation.Kind kind, String message) {}
}
