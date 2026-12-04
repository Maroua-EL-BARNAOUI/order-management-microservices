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
import org.axonframework.queryhandling.QueryHandler;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Component
@Transactional(readOnly = true)
public class InventoryQueryHandler {
    private static final Sort NAME_ORDER = Sort.by("name", "id");

    private final CategoryRepository categories;
    private final ProductRepository products;

    public InventoryQueryHandler(CategoryRepository categories, ProductRepository products) {
        this.categories = categories;
        this.products = products;
    }

    @QueryHandler
    public CategoryList handle(GetAllCategoriesQuery query) {
        return new CategoryList(categories.findAll(NAME_ORDER).stream().map(Category::toDto).toList());
    }

    @QueryHandler
    public Optional<CategoryDto> handle(GetCategoryByIdQuery query) {
        return categories.findById(query.id()).map(Category::toDto);
    }

    @QueryHandler
    public ProductList handle(GetAllProductsQuery query) {
        return new ProductList(products.findAll(NAME_ORDER).stream().map(Product::toDto).toList());
    }

    @QueryHandler
    public Optional<ProductDto> handle(GetProductByIdQuery query) {
        return products.findById(query.id()).map(Product::toDto);
    }

    @QueryHandler
    public ProductList handle(GetProductsByCategoryQuery query) {
        return new ProductList(products.findAllByCategory_Id(query.categoryId(), NAME_ORDER)
                .stream().map(Product::toDto).toList());
    }
}
