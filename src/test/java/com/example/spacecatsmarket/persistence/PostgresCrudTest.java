package com.example.spacecatsmarket.persistence;

import com.example.spacecatsmarket.domain.*;
import jakarta.persistence.EntityManager;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.dao.DataIntegrityViolationException;
import static org.assertj.core.api.Assertions.*;

@DataJpaTest(properties={
    "spring.datasource.url=jdbc:tc:postgresql:16-alpine:///spacecats",
    "spring.datasource.driver-class-name=org.testcontainers.jdbc.ContainerDatabaseDriver"
})
@AutoConfigureTestDatabase(replace=AutoConfigureTestDatabase.Replace.NONE)
class PostgresCrudTest {
    @Autowired CategoryRepository categories;
    @Autowired ProductRepository products;
    @Autowired OrderRepository orders;
    @Autowired EntityManager em;

    @Test
    void persistsUpdatesAndDeletesAllThreeAggregates() {
        categories.saveAndFlush(new Category("games", "Games", "Games for cats"));
        products.saveAndFlush(new Product("ball", "Moon Ball", "Bouncy", BigDecimal.TEN, "games", "a@b.co", 5));
        UUID id = UUID.randomUUID();
        var line = new OrderItem("ball", 2, BigDecimal.TEN);
        orders.saveAndFlush(new Order(id, "a@b.co", List.of("Luna"), List.of(line), Instant.now()));
        em.clear();
        assertThat(categories.findById("games").orElseThrow().getName()).isEqualTo("Games");
        assertThat(products.findById("ball").orElseThrow().getStockQuantity()).isEqualTo(5);
        var order = orders.findByOrderNumber(id).orElseThrow();
        assertThat(order.getTotalPrice()).isEqualByComparingTo("20");
        order.getItems().add(new OrderItem("ball", 1, BigDecimal.TEN));
        orders.saveAndFlush(order);
        products.saveAndFlush(new Product("ball", "Moon Ball", "Bouncy", BigDecimal.TEN, "games", "a@b.co", 3));
        categories.saveAndFlush(new Category("games", "Cat games", "Games for cats"));
        em.clear();
        assertThat(orders.bestsellers(Instant.EPOCH)).singleElement().satisfies(row -> {
            assertThat(row.getProductId()).isEqualTo("ball");
            assertThat(row.getUnits()).isEqualTo(3);
        });
        assertThat(products.findById("ball").orElseThrow().getStockQuantity()).isEqualTo(3);
        assertThat(categories.findById("games").orElseThrow().getName()).isEqualTo("Cat games");
        orders.delete(orders.findByOrderNumber(id).orElseThrow());
        orders.flush();
        products.deleteById("ball");
        products.flush();
        categories.deleteById("games");
        categories.flush();
        assertThat(orders.findByOrderNumber(id)).isEmpty();
        assertThat(products.findById("ball")).isEmpty();
        assertThat(categories.findById("games")).isEmpty();
    }

    @Test
    void rejectsDuplicateNameInsideCategory() {
        var duplicate = new Product("another-yarn", "Star Antigravity Yarn", "Yarn", BigDecimal.ONE,
                "cat-toys", "shop@example.com", 1);
        assertThatThrownBy(() -> products.saveAndFlush(duplicate)).isInstanceOf(DataIntegrityViolationException.class);
    }
}
