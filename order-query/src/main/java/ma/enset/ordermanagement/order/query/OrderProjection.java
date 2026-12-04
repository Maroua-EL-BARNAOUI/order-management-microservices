package ma.enset.ordermanagement.order.query;

import ma.enset.ordermanagement.api.order.OrderCreatedEvent;
import ma.enset.ordermanagement.api.order.OrderStatusUpdatedEvent;
import org.axonframework.config.ProcessingGroup;
import org.axonframework.eventhandling.EventHandler;
import org.axonframework.eventhandling.ReplayStatus;
import org.springframework.stereotype.Component;

@Component
@ProcessingGroup("order-projection")
public class OrderProjection {
    private final OrderRepository orders;
    private final OrderOutboxRepository outbox;

    public OrderProjection(OrderRepository orders, OrderOutboxRepository outbox) {
        this.orders = orders;
        this.outbox = outbox;
    }

    @EventHandler
    public void on(OrderCreatedEvent event, ReplayStatus replayStatus) {
        if (!orders.existsById(event.id())) {
            orders.save(new Order(event));
            if (!replayStatus.isReplay()) {
                outbox.save(new OrderOutboxEntry(event));
            }
        }
    }

    @EventHandler
    public void on(OrderStatusUpdatedEvent event) {
        var order = orders.findById(event.id())
                .orElseThrow(() -> new IllegalStateException("Missing order projection for " + event.id()));
        order.updateStatus(event);
    }
}
