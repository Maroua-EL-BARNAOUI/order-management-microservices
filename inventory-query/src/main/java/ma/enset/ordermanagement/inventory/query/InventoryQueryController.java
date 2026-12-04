package ma.enset.ordermanagement.inventory.query;

import ma.enset.ordermanagement.api.inventory.CategoryDto;
import ma.enset.ordermanagement.api.inventory.CategoryList;
import ma.enset.ordermanagement.api.inventory.GetAllCategoriesQuery;
import ma.enset.ordermanagement.api.inventory.GetAllProductsQuery;
import ma.enset.ordermanagement.api.inventory.GetCategoryByIdQuery;
import ma.enset.ordermanagement.api.inventory.GetProductByIdQuery;
import ma.enset.ordermanagement.api.inventory.GetProductsByCategoryQuery;
import ma.enset.ordermanagement.api.inventory.ProductDto;
import ma.enset.ordermanagement.api.inventory.ProductList;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/api/query")
public class InventoryQueryController {
    private final QueryGateway queryGateway;

    public InventoryQueryController(QueryGateway queryGateway) {
        this.queryGateway = queryGateway;
    }

    @GetMapping("/categories")
    public CompletableFuture<List<CategoryDto>> findCategories() {
        return queryGateway.query(new GetAllCategoriesQuery(), ResponseTypes.instanceOf(CategoryList.class))
                .thenApply(CategoryList::categories);
    }

    @GetMapping("/categories/{id}")
    public CompletableFuture<ResponseEntity<CategoryDto>> findCategory(@PathVariable UUID id) {
        return queryGateway.query(new GetCategoryByIdQuery(id), ResponseTypes.optionalInstanceOf(CategoryDto.class))
                .thenApply(ResponseEntity::of);
    }

    @GetMapping("/products")
    public CompletableFuture<List<ProductDto>> findProducts() {
        return queryGateway.query(new GetAllProductsQuery(), ResponseTypes.instanceOf(ProductList.class))
                .thenApply(ProductList::products);
    }

    @GetMapping("/products/{id}")
    public CompletableFuture<ResponseEntity<ProductDto>> findProduct(@PathVariable UUID id) {
        return queryGateway.query(new GetProductByIdQuery(id), ResponseTypes.optionalInstanceOf(ProductDto.class))
                .thenApply(ResponseEntity::of);
    }

    @GetMapping("/categories/{id}/products")
    public CompletableFuture<List<ProductDto>> findProductsByCategory(@PathVariable UUID id) {
        return queryGateway.query(new GetProductsByCategoryQuery(id), ResponseTypes.instanceOf(ProductList.class))
                .thenApply(ProductList::products);
    }
}
