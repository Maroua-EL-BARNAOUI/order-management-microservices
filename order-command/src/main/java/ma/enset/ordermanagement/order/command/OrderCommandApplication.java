package ma.enset.ordermanagement.order.command;

import ma.enset.ordermanagement.security.ApiSecurity;
import org.springframework.boot.SpringApplication;
import org.springframework.context.annotation.Import;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@Import(ApiSecurity.class)
public class OrderCommandApplication {
    public static void main(String[] args) {
        SpringApplication.run(OrderCommandApplication.class, args);
    }
}
