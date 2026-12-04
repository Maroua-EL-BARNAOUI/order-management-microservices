package ma.enset.ordermanagement.analytics;

import ma.enset.ordermanagement.api.analytics.OrderWindowDto;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.List;

@RestController
@RequestMapping("/api/query/analytics")
public class OrderAnalyticsController {
    private final OrderWindowFeed feed;

    public OrderAnalyticsController(OrderWindowFeed feed) {
        this.feed = feed;
    }

    @GetMapping("/windows")
    public List<OrderWindowDto> windows(@RequestParam(defaultValue = "20") int limit) {
        if (limit < 1 || limit > OrderWindowFeed.HISTORY_LIMIT) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Limit must be between 1 and 60");
        }
        return feed.recent(limit);
    }

    @GetMapping(path = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public ResponseEntity<SseEmitter> stream() {
        return ResponseEntity.ok().header("Cache-Control", "no-cache").header("X-Accel-Buffering", "no")
                .body(feed.subscribe());
    }
}
