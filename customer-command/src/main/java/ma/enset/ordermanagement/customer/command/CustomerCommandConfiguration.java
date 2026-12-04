package ma.enset.ordermanagement.customer.command;

import org.axonframework.commandhandling.CommandBus;
import org.axonframework.commandhandling.CommandExecutionException;
import org.axonframework.modelling.command.AggregateNotFoundException;
import org.springframework.beans.factory.SmartInitializingSingleton;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
public class CustomerCommandConfiguration {
    @Bean
    SmartInitializingSingleton customerCommandErrorDetails(CommandBus commandBus) {
        return () -> commandBus.registerHandlerInterceptor((unitOfWork, chain) -> {
            try {
                return chain.proceed();
            } catch (AggregateNotFoundException exception) {
                throw new CommandExecutionException("Customer not found.", exception, Failure.NOT_FOUND);
            }
        });
    }

    enum Failure {
        NOT_FOUND
    }
}
