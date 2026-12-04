package ma.enset.ordermanagement.order.query;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import java.util.List;
import java.util.UUID;

public interface OrderOutboxRepository extends JpaRepository<OrderOutboxEntry, UUID> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    List<OrderOutboxEntry> findTop20ByOrderByOrderDateAscIdAsc();
}
