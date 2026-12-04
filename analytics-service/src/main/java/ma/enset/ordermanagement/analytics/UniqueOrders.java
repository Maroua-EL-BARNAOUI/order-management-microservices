package ma.enset.ordermanagement.analytics;

import ma.enset.ordermanagement.api.analytics.OrderCreatedMessage;
import org.apache.kafka.streams.processor.api.ContextualFixedKeyProcessor;
import org.apache.kafka.streams.processor.api.FixedKeyProcessorContext;
import org.apache.kafka.streams.processor.api.FixedKeyRecord;
import org.apache.kafka.streams.state.WindowStore;

class UniqueOrders extends ContextualFixedKeyProcessor<String, OrderCreatedMessage, OrderCreatedMessage> {
    private WindowStore<String, Long> received;

    @Override
    public void init(FixedKeyProcessorContext<String, OrderCreatedMessage> context) {
        super.init(context);
        received = context.getStateStore(OrderAnalyticsTopology.ORDER_IDS_STORE);
    }

    @Override
    public void process(FixedKeyRecord<String, OrderCreatedMessage> record) {
        long orderTime = record.value().orderDate().toEpochMilli();
        if (received.fetch(record.key(), orderTime) == null) {
            received.put(record.key(), orderTime, orderTime);
            context().forward(record.withTimestamp(orderTime));
        }
    }
}
