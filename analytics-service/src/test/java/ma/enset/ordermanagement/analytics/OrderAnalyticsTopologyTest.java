package ma.enset.ordermanagement.analytics;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import ma.enset.ordermanagement.api.analytics.OrderCreatedMessage;
import ma.enset.ordermanagement.api.analytics.OrderWindowDto;
import org.apache.kafka.common.serialization.Serdes;
import org.apache.kafka.streams.StreamsBuilder;
import org.apache.kafka.streams.StreamsConfig;
import org.apache.kafka.streams.TestInputTopic;
import org.apache.kafka.streams.TopologyTestDriver;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.kafka.support.serializer.JsonSerde;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.Instant;
import java.util.Properties;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class OrderAnalyticsTopologyTest {
    private static final String INPUT = "orders.created";
    private static final String OUTPUT = "orders.analytics.windows";
    private static final Instant START = Instant.parse("2026-01-01T00:00:00Z");

    @TempDir
    Path stateDir;

    @Test
    void aggregatesByOrderDateAndIgnoresDuplicateRetries() {
        var mapper = new ObjectMapper().findAndRegisterModules().disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        var builder = new StreamsBuilder();
        new OrderAnalyticsTopology().orderWindows(builder, mapper, INPUT, OUTPUT);
        var config = new Properties();
        config.put(StreamsConfig.APPLICATION_ID_CONFIG, "orders-test");
        config.put(StreamsConfig.BOOTSTRAP_SERVERS_CONFIG, "localhost:9092");
        config.put(StreamsConfig.STATE_DIR_CONFIG, stateDir.toString());
        config.put(StreamsConfig.STATESTORE_CACHE_MAX_BYTES_CONFIG, 0);

        try (var driver = new TopologyTestDriver(builder.build(), config)) {
            var input = driver.createInputTopic(INPUT, Serdes.String().serializer(),
                    new JsonSerde<>(OrderCreatedMessage.class, mapper).noTypeInfo().serializer());
            var output = driver.createOutputTopic(OUTPUT, Serdes.String().deserializer(),
                    new JsonSerde<>(OrderWindowDto.class, mapper).ignoreTypeHeaders().deserializer());

            var first = order(1, "19.90");
            publish(input, first);
            publish(input, first);
            publish(input, order(4, "3.15"));
            publish(input, order(5, "7.00"));
            publish(input, order(2, "1.20"));

            assertThat(output.readValuesToList()).containsExactly(
                    new OrderWindowDto(START, START.plusSeconds(5), 1, new BigDecimal("19.90")),
                    new OrderWindowDto(START, START.plusSeconds(5), 2, new BigDecimal("23.05")),
                    new OrderWindowDto(START.plusSeconds(5), START.plusSeconds(10), 1, new BigDecimal("7.00")),
                    new OrderWindowDto(START, START.plusSeconds(5), 3, new BigDecimal("24.25")));

            var store = driver.<String, OrderAnalyticsTopology.OrderTotals>getWindowStore(OrderAnalyticsTopology.WINDOW_STORE);
            assertThat(store.fetch(OrderAnalyticsTopology.GROUP_KEY, START.toEpochMilli()))
                    .isEqualTo(new OrderAnalyticsTopology.OrderTotals(3, new BigDecimal("24.25")));

            publish(input, order(35, "2.00"));
            assertThat(output.readKeyValue().key).isEqualTo(Long.toString(START.plusSeconds(35).toEpochMilli()));
            publish(input, order(3, "4.00"));
            assertThat(output.isEmpty()).isTrue();
        }
    }

    private static OrderCreatedMessage order(int seconds, String amount) {
        return new OrderCreatedMessage(UUID.randomUUID(), START.plusSeconds(seconds), new BigDecimal(amount));
    }

    private static void publish(TestInputTopic<String, OrderCreatedMessage> input, OrderCreatedMessage order) {
        input.pipeInput(order.id().toString(), order, START.plusSeconds(60));
    }
}
