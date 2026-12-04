package com.example.spacecatsmarket.application;

import com.example.spacecatsmarket.application.exception.ProductNotFoundException;
import com.example.spacecatsmarket.domain.Product;
import com.example.spacecatsmarket.persistence.ProductRepository;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;

@Service
@Transactional
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository products;

    @Transactional(readOnly = true)
    public ProductPage findAll(int page, int size) {
        var result = products.findAll(PageRequest.of(page, size, Sort.by("id")));
        return new ProductPage(result.getContent(), page, size, result.getTotalElements());
    }

    @Transactional(readOnly = true)
    public Product findById(String id) {
        return getProductOrThrow(id);
    }

    public Product create(ProductCommand command) {
        String id = UUID.randomUUID().toString();
        Product product = toProduct(id, command);
        return products.save(product);
    }

    public Product update(String id, ProductCommand command) {
        getProductOrThrow(id);
        return products.save(toProduct(id, command));
    }

    public void delete(String id) {
        products.delete(getProductOrThrow(id));
    }

    private Product getProductOrThrow(String id) {
        return products.findById(id).orElseThrow(() -> new ProductNotFoundException(id));
    }

    private Product toProduct(String id, ProductCommand command) {
        return new Product(
                id,
                command.name(),
                command.description(),
                command.price(),
                command.categoryId(),
                command.sellerEmail(),
                command.stockQuantity()
        );
    }

}
