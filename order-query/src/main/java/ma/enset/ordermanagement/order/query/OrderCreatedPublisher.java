package ma.enset.ordermanagement.order.query;

import ma.enset.ordermanagement.api.analytics.OrderCreatedMessage;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

@Component
public class OrderCreatedPublisher {
    private final OrderOutboxRepository outbox;
    private final KafkaTemplate<String, OrderCreatedMessage> kafka;
    private final String topic;

    public OrderCreatedPublisher(OrderOutboxRepository outbox, KafkaTemplate<String, OrderCreatedMessage> kafka,
                                 @Value("${analytics.orders-created-topic}") String topic) {
        this.outbox = outbox;
        this.kafka = kafka;
        this.topic = topic;
    }

    @Scheduled(fixedDelay = 1000)
    @Transactional(rollbackFor = {InterruptedException.class, ExecutionException.class, TimeoutException.class})
    public void publishPendingOrders() throws InterruptedException, ExecutionException, TimeoutException {
        for (var entry : outbox.findTop20ByOrderByOrderDateAscIdAsc()) {
            var order = entry.toMessage();
            var record = new ProducerRecord<>(topic, null, order.orderDate().toEpochMilli(),
                    order.id().toString(), order);
            kafka.send(record).get(8, TimeUnit.SECONDS);
            outbox.delete(entry);
        }
    }
}
