package ma.enset.ordermanagement.inventory.query;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import ma.enset.ordermanagement.api.inventory.CategoryDetails;
import ma.enset.ordermanagement.api.inventory.CategoryDto;

import java.util.UUID;

@Entity
@Table(name = "categories")
public class Category {
    @Id
    private UUID id;

    @Column(nullable = false, length = 120)
    private String name;

    @Column(length = 255)
    private String description;

    protected Category() {}

    public Category(UUID id, CategoryDetails details) {
        this.id = id;
        this.name = details.name();
        this.description = details.description();
    }

    public UUID getId() {
        return id;
    }

    public CategoryDto toDto() {
        return new CategoryDto(id, name, description);
    }
}
