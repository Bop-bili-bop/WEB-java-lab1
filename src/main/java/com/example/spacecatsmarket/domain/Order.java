package com.example.spacecatsmarket.domain;

import org.hibernate.annotations.NaturalId;
import java.util.ArrayList;
import java.util.UUID;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Objects;

@Entity
@Table(name = "market_order")
public class Order {

    protected Order() {}

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "orders")
    @SequenceGenerator(name = "orders", sequenceName = "order_seq", allocationSize = 1)
    @Column(name = "id")
    private Long databaseId;
    @NaturalId
    private UUID orderNumber;
    @ElementCollection
    @CollectionTable(name = "order_cat", joinColumns = @JoinColumn(name = "order_id"))
    @OrderColumn(name = "position")
    @Column(name = "cat_name")
    private List<String> catNames;
    private String customerEmail;
    @ElementCollection
    @CollectionTable(name = "order_line", joinColumns = @JoinColumn(name = "order_id"))
    @OrderColumn(name = "line_no")
    private List<OrderItem> items;

    private Instant createdAt;

    public Order(UUID orderNumber, String customerEmail, List<String> catNames, List<OrderItem> items, Instant createdAt) {
        this.orderNumber = Objects.requireNonNull(orderNumber);
        this.catNames = new ArrayList<>(catNames);
        this.customerEmail = Objects.requireNonNull(customerEmail, "customerEmail must not be null");
        if (customerEmail.isBlank()) {
            throw new IllegalArgumentException("customerEmail must not be blank");
        }
        this.items = new ArrayList<>(items);
        if (this.items.isEmpty()) {
            throw new IllegalArgumentException("items must not be empty");
        }
        this.createdAt = Objects.requireNonNull(createdAt, "createdAt must not be null");
    }

    public String getId() {
        return orderNumber.toString();
    }

    public List<String> getCatNames() { return List.copyOf(catNames); }

    public String getCustomerEmail() {
        return customerEmail;
    }

    public List<OrderItem> getItems() {
        return items;
    }

    public BigDecimal getTotalPrice() {
        return items.stream().map(OrderItem::getSubtotal).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
