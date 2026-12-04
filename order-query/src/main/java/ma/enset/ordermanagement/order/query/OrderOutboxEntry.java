package ma.enset.ordermanagement.order.query;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import ma.enset.ordermanagement.api.analytics.OrderCreatedMessage;
import ma.enset.ordermanagement.api.order.OrderCreatedEvent;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "order_outbox", indexes = @Index(name = "idx_order_outbox_date", columnList = "order_date,id"))
public class OrderOutboxEntry {
    @Id
    private UUID id;

    @Column(name = "order_date", nullable = false)
    private Instant orderDate;

    @Column(nullable = false, precision = 33, scale = 2)
    private BigDecimal total;

    protected OrderOutboxEntry() {}

    OrderOutboxEntry(OrderCreatedEvent event) {
        id = event.id();
        orderDate = event.orderDate();
        total = event.total();
    }

    OrderCreatedMessage toMessage() {
        return new OrderCreatedMessage(id, orderDate, total);
    }
}
