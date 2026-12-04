package ma.enset.ordermanagement.inventory.query;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import ma.enset.ordermanagement.api.inventory.ProductDetails;
import ma.enset.ordermanagement.api.inventory.ProductDto;
import ma.enset.ordermanagement.api.inventory.ProductStatus;

import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "products")
public class Product {
    @Id
    private UUID id;

    @Column(nullable = false, length = 120)
    private String name;

    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal price;

    @Column(nullable = false)
    private int stockQuantity;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ProductStatus status;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "category_id", nullable = false, foreignKey = @ForeignKey(name = "fk_products_category"))
    private Category category;

    protected Product() {}

    public Product(UUID id, ProductDetails details, int stockQuantity, ProductStatus status, Category category) {
        this.id = id;
        updateDetails(details, category);
        updateStock(stockQuantity, status);
    }

    public void updateDetails(ProductDetails details, Category category) {
        this.name = details.name();
        this.price = details.price();
        this.category = category;
    }

    public void updateStatus(ProductStatus status) {
        this.status = status;
    }

    public void updateStock(int stockQuantity, ProductStatus status) {
        this.stockQuantity = stockQuantity;
        this.status = status;
    }

    public ProductDto toDto() {
        return new ProductDto(id, name, price, stockQuantity, status, category.getId());
    }
}
