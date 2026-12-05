package ma.enset.ordermanagement.order.query;

import ma.enset.ordermanagement.security.ApiSecurity;
import org.springframework.boot.SpringApplication;
import org.springframework.context.annotation.Import;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@Import(ApiSecurity.class)
@EnableScheduling
public class OrderQueryApplication {
    public static void main(String[] args) {
        SpringApplication.run(OrderQueryApplication.class, args);
    }
}
