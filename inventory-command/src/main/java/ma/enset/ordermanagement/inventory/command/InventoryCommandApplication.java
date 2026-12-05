package ma.enset.ordermanagement.inventory.command;

import ma.enset.ordermanagement.security.ApiSecurity;
import org.springframework.boot.SpringApplication;
import org.springframework.context.annotation.Import;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@Import(ApiSecurity.class)
public class InventoryCommandApplication {
    public static void main(String[] args) {
        SpringApplication.run(InventoryCommandApplication.class, args);
    }
}
