package ma.enset.ordermanagement.customer.query;

import org.axonframework.config.ConfigurerModule;
import org.axonframework.eventhandling.PropagatingErrorHandler;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
public class CustomerProjectionConfiguration {
    @Bean
    ConfigurerModule customerProjectionErrorHandling() {
        return configurer -> configurer.eventProcessing()
                .registerListenerInvocationErrorHandler("customer-projection",
                        configuration -> PropagatingErrorHandler.instance());
    }
}
