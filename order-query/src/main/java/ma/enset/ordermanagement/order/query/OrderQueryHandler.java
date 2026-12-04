package ma.enset.ordermanagement.order.query;

import ma.enset.ordermanagement.api.order.GetAllOrdersQuery;
import ma.enset.ordermanagement.api.order.GetOrderByIdQuery;
import ma.enset.ordermanagement.api.order.GetOrdersByCustomerQuery;
import ma.enset.ordermanagement.api.order.GetOrdersByStatusQuery;
import ma.enset.ordermanagement.api.order.OrderDto;
import ma.enset.ordermanagement.api.order.OrderList;
import org.axonframework.queryhandling.QueryHandler;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Component
@Transactional(readOnly = true)
public class OrderQueryHandler {
    private static final Sort RECENT_FIRST = Sort.by(Sort.Order.desc("orderDate"), Sort.Order.desc("id"));

    private final OrderRepository orders;

    public OrderQueryHandler(OrderRepository orders) {
        this.orders = orders;
    }

    @QueryHandler
    public OrderList handle(GetAllOrdersQuery query) {
        return toList(orders.findAll(RECENT_FIRST));
    }

    @QueryHandler
    public Optional<OrderDto> handle(GetOrderByIdQuery query) {
        return orders.findById(query.id()).map(Order::toDto);
    }

    @QueryHandler
    public OrderList handle(GetOrdersByCustomerQuery query) {
        return toList(orders.findAllByCustomerId(query.customerId(), RECENT_FIRST));
    }

    @QueryHandler
    public OrderList handle(GetOrdersByStatusQuery query) {
        return toList(orders.findAllByStatus(query.status(), RECENT_FIRST));
    }

    private static OrderList toList(List<Order> orders) {
        return new OrderList(orders.stream().map(Order::toDto).toList());
    }
}
