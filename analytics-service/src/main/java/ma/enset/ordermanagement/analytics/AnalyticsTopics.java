package ma.enset.ordermanagement.analytics;

import org.apache.kafka.clients.admin.NewTopic;
import org.apache.kafka.common.config.TopicConfig;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

import java.time.Duration;

@Configuration(proxyBeanMethods = false)
class AnalyticsTopics {
    private static final String RETENTION_MS = Long.toString(Duration.ofDays(7).toMillis());

    @Bean
    NewTopic createdOrdersTopic(@Value("${analytics.orders-created-topic}") String name) {
        return TopicBuilder.name(name).partitions(1).replicas(1)
                .config(TopicConfig.RETENTION_MS_CONFIG, RETENTION_MS)
                .build();
    }

    @Bean
    NewTopic orderWindowsTopic(@Value("${analytics.windows-topic}") String name) {
        return TopicBuilder.name(name).partitions(1).replicas(1).compact()
                .config(TopicConfig.CLEANUP_POLICY_CONFIG, "compact,delete")
                .config(TopicConfig.RETENTION_MS_CONFIG, RETENTION_MS)
                .build();
    }
}
