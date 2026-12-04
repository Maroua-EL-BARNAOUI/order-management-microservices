package ma.enset.ordermanagement.order.query;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;
import ma.enset.ordermanagement.api.order.OrderCreatedEvent;
import ma.enset.ordermanagement.api.order.OrderDto;
import ma.enset.ordermanagement.api.order.OrderStatus;
import ma.enset.ordermanagement.api.order.OrderStatusUpdatedEvent;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity(name = "CustomerOrder")
@Table(name = "orders")
public class Order {
    @Id
    private UUID id;

    @Column(nullable = false)
    private UUID customerId;

    @Column(nullable = false)
    private Instant orderDate;

    private LocalDate deliveryDate;

    @Column(nullable = false, length = 255)
    private String deliveryAddress;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private OrderStatus status;

    @Column(nullable = false, precision = 33, scale = 2)
    private BigDecimal total;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL)
    @OrderColumn(name = "line_position")
    private List<OrderLine> lines = new ArrayList<>();

    protected Order() {}

    public Order(OrderCreatedEvent event) {
        this.id = event.id();
        this.customerId = event.customerId();
        this.orderDate = event.orderDate();
        this.deliveryAddress = event.deliveryAddress();
        this.status = OrderStatus.CREATED;
        this.total = event.total();
        for (var line : event.lines()) {
            lines.add(new OrderLine(this, line));
        }
    }

    public void updateStatus(OrderStatusUpdatedEvent event) {
        status = event.status();
        deliveryDate = event.deliveryDate();
    }

    public OrderDto toDto() {
        return new OrderDto(id, customerId, orderDate, deliveryDate, deliveryAddress, status,
                lines.stream().map(OrderLine::toDto).toList(), total);
    }
}
