package ma.enset.ordermanagement.inventory.query;

import org.axonframework.config.ConfigurerModule;
import org.axonframework.eventhandling.PropagatingErrorHandler;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
public class InventoryProjectionConfiguration {
    @Bean
    ConfigurerModule inventoryProjectionErrorHandling() {
        return configurer -> configurer.eventProcessing()
                .registerListenerInvocationErrorHandler("inventory-projection",
                        configuration -> PropagatingErrorHandler.instance());
    }
}
