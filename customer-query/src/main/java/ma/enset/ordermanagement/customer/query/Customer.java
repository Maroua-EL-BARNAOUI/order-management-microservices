package ma.enset.ordermanagement.customer.query;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import ma.enset.ordermanagement.api.customer.CustomerDetails;
import ma.enset.ordermanagement.api.customer.CustomerDto;

import java.util.UUID;

@Entity
@Table(name = "customers")
public class Customer {
    @Id
    private UUID id;

    @Column(nullable = false, length = 120)
    private String name;

    @Column(length = 255)
    private String address;

    @Column(nullable = false, length = 254)
    private String email;

    @Column(length = 40)
    private String phone;

    protected Customer() {}

    public Customer(UUID id, CustomerDetails details) {
        this.id = id;
        this.name = details.name();
        this.address = details.address();
        this.email = details.email();
        this.phone = details.phone();
    }

    public CustomerDto toDto() {
        return new CustomerDto(id, name, address, email, phone);
    }
}
