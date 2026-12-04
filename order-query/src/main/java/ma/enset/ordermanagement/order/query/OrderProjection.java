package ma.enset.ordermanagement.order.query;

import ma.enset.ordermanagement.api.order.OrderCreatedEvent;
import ma.enset.ordermanagement.api.order.OrderStatusUpdatedEvent;
import org.axonframework.config.ProcessingGroup;
import org.axonframework.eventhandling.EventHandler;
import org.springframework.stereotype.Component;

@Component
@ProcessingGroup("order-projection")
public class OrderProjection {
    private final OrderRepository orders;

    public OrderProjection(OrderRepository orders) {
        this.orders = orders;
    }

    @EventHandler
    public void on(OrderCreatedEvent event) {
        if (!orders.existsById(event.id())) {
            orders.save(new Order(event));
        }
    }

    @EventHandler
    public void on(OrderStatusUpdatedEvent event) {
        var order = orders.findById(event.id())
                .orElseThrow(() -> new IllegalStateException("Missing order projection for " + event.id()));
        order.updateStatus(event);
    }
}
