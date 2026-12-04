package ma.enset.ordermanagement.analytics;

import ma.enset.ordermanagement.api.analytics.OrderWindowDto;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.annotation.PartitionOffset;
import org.springframework.kafka.annotation.TopicPartition;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.time.Duration;
import java.time.Instant;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.TreeMap;

@Component
class OrderWindowFeed {
    static final int HISTORY_LIMIT = 60;
    private final TreeMap<Instant, OrderWindowDto> latest = new TreeMap<>();
    private final Set<SseEmitter> subscribers = new HashSet<>();

    @KafkaListener(id = "order-window-updates", groupId = "${spring.kafka.streams.application-id}-http",
            topicPartitions = @TopicPartition(topic = "${analytics.windows-topic}", partitionOffsets =
                    @PartitionOffset(partition = "0", initialOffset = "0", seekPosition = "BEGINNING")))
    synchronized void update(OrderWindowDto window) {
        latest.put(window.windowStart(), window);
        if (latest.size() > HISTORY_LIMIT) {
            latest.pollFirstEntry();
        }
        for (var subscriber : List.copyOf(subscribers)) {
            send(subscriber, windowEvent(window));
        }
    }

    synchronized List<OrderWindowDto> recent(int limit) {
        return latest.descendingMap().values().stream().limit(limit).toList();
    }

    synchronized SseEmitter subscribe() {
        var emitter = new SseEmitter(Duration.ofMinutes(30).toMillis());
        emitter.onCompletion(() -> remove(emitter));
        emitter.onTimeout(() -> remove(emitter));
        emitter.onError(error -> remove(emitter));
        subscribers.add(emitter);
        send(emitter, SseEmitter.event().comment("connected"));
        for (var window : latest.values()) {
            send(emitter, windowEvent(window));
        }
        return emitter;
    }

    @Scheduled(fixedDelay = 15000)
    synchronized void heartbeat() {
        for (var subscriber : List.copyOf(subscribers)) {
            send(subscriber, SseEmitter.event().comment("keep-alive"));
        }
    }

    private static SseEmitter.SseEventBuilder windowEvent(OrderWindowDto window) {
        return SseEmitter.event().id(window.windowStart().toString()).name("window").data(window);
    }

    private void send(SseEmitter emitter, SseEmitter.SseEventBuilder event) {
        try {
            emitter.send(event);
        } catch (IOException | IllegalStateException disconnected) {
            remove(emitter);
        }
    }

    private synchronized void remove(SseEmitter emitter) {
        subscribers.remove(emitter);
    }
}
