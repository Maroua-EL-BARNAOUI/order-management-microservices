package ma.enset.ordermanagement.analytics;

import com.fasterxml.jackson.databind.ObjectMapper;
import ma.enset.ordermanagement.api.analytics.OrderCreatedMessage;
import ma.enset.ordermanagement.api.analytics.OrderWindowDto;
import org.apache.kafka.common.serialization.Serdes;
import org.apache.kafka.common.utils.Bytes;
import org.apache.kafka.streams.KeyValue;
import org.apache.kafka.streams.StreamsBuilder;
import org.apache.kafka.streams.kstream.Consumed;
import org.apache.kafka.streams.kstream.Grouped;
import org.apache.kafka.streams.kstream.KStream;
import org.apache.kafka.streams.kstream.Materialized;
import org.apache.kafka.streams.kstream.Produced;
import org.apache.kafka.streams.kstream.TimeWindows;
import org.apache.kafka.streams.state.Stores;
import org.apache.kafka.streams.state.WindowStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.support.serializer.JsonSerde;

import java.math.BigDecimal;
import java.time.Duration;

@Configuration(proxyBeanMethods = false)
class OrderAnalyticsTopology {
    static final String WINDOW_STORE = "order-totals-by-window";
    static final String ORDER_IDS_STORE = "order-ids-by-date";
    static final String GROUP_KEY = "orders";
    private static final Duration WINDOW_SIZE = Duration.ofSeconds(5);
    private static final Duration GRACE = Duration.ofSeconds(30);
    private static final Duration RETENTION = Duration.ofHours(1);

    @Bean
    KStream<String, OrderWindowDto> orderWindows(
            StreamsBuilder builder, ObjectMapper mapper,
            @Value("${analytics.orders-created-topic}") String input,
            @Value("${analytics.windows-topic}") String output) {
        var orderJson = new JsonSerde<>(OrderCreatedMessage.class, mapper).noTypeInfo().ignoreTypeHeaders();
        var aggregateJson = new JsonSerde<>(OrderTotals.class, mapper).noTypeInfo().ignoreTypeHeaders();
        var windowJson = new JsonSerde<>(OrderWindowDto.class, mapper).noTypeInfo().ignoreTypeHeaders();
        builder.addStateStore(Stores.windowStoreBuilder(
                Stores.persistentWindowStore(ORDER_IDS_STORE, RETENTION, WINDOW_SIZE, false),
                Serdes.String(), Serdes.Long()));

        var windows = builder.stream(input, Consumed.with(Serdes.String(), orderJson))
                .filter((key, order) -> order != null && key != null && order.id() != null
                        && key.equals(order.id().toString()) && order.orderDate() != null
                        && order.total() != null && order.total().signum() >= 0)
                .processValues(UniqueOrders::new, ORDER_IDS_STORE)
                .groupBy((key, order) -> GROUP_KEY, Grouped.with(Serdes.String(), orderJson))
                .windowedBy(TimeWindows.ofSizeAndGrace(WINDOW_SIZE, GRACE))
                .aggregate(OrderTotals::empty, (key, order, totals) -> totals.add(order.total()),
                        Materialized.<String, OrderTotals, WindowStore<Bytes, byte[]>>as(WINDOW_STORE)
                                .withKeySerde(Serdes.String()).withValueSerde(aggregateJson)
                                .withRetention(RETENTION))
                .toStream()
                .map((window, totals) -> KeyValue.pair(Long.toString(window.window().start()),
                        new OrderWindowDto(window.window().startTime(), window.window().endTime(),
                                totals.count(), totals.total())));
        windows.to(output, Produced.with(Serdes.String(), windowJson));
        return windows;
    }

    record OrderTotals(long count, BigDecimal total) {
        static OrderTotals empty() {
            return new OrderTotals(0, BigDecimal.ZERO);
        }

        OrderTotals add(BigDecimal amount) {
            return new OrderTotals(count + 1, total.add(amount));
        }
    }
}
