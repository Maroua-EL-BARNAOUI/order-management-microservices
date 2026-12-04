package ma.enset.ordermanagement.order.query;

import ma.enset.ordermanagement.api.order.OrderStatus;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface OrderRepository extends JpaRepository<Order, UUID> {
    @Override
    @EntityGraph(attributePaths = "lines")
    List<Order> findAll(Sort sort);

    @EntityGraph(attributePaths = "lines")
    List<Order> findAllByCustomerId(UUID customerId, Sort sort);

    @EntityGraph(attributePaths = "lines")
    List<Order> findAllByStatus(OrderStatus status, Sort sort);
}
