package ma.enset.ordermanagement.customer.query;

import ma.enset.ordermanagement.security.ApiSecurity;
import org.springframework.boot.SpringApplication;
import org.springframework.context.annotation.Import;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@Import(ApiSecurity.class)
public class CustomerQueryApplication {
    public static void main(String[] args) {
        SpringApplication.run(CustomerQueryApplication.class, args);
    }
}
