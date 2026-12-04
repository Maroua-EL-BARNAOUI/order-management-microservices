package ma.enset.ordermanagement.order.query;

import org.axonframework.config.ConfigurerModule;
import org.axonframework.eventhandling.PropagatingErrorHandler;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
public class OrderProjectionConfiguration {
    @Bean
    ConfigurerModule orderProjectionErrorHandling() {
        return configurer -> configurer.eventProcessing()
                .registerListenerInvocationErrorHandler("order-projection",
                        configuration -> PropagatingErrorHandler.instance());
    }
}
