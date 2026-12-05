package ma.enset.ordermanagement.inventory.query;

import ma.enset.ordermanagement.security.ApiSecurity;
import org.springframework.boot.SpringApplication;
import org.springframework.context.annotation.Import;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@Import(ApiSecurity.class)
public class InventoryQueryApplication {
    public static void main(String[] args) {
        SpringApplication.run(InventoryQueryApplication.class, args);
    }
}
