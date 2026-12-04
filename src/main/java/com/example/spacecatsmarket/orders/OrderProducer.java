package com.example.spacecatsmarket.orders;

import com.example.spacecatsmarket.domain.Order;
import com.example.spacecatsmarket.domain.OrderItem;
import com.example.spacecatsmarket.application.ProductService;
import java.time.Instant;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import lombok.RequiredArgsConstructor;
import org.apache.avro.generic.GenericRecord;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class OrderProducer {
    private final ProductService products;
    private final KafkaTemplate<String, GenericRecord> kafka;

    @Transactional(readOnly = true)
    public CompletableFuture<String> sendOrder(OrderRequest request) {
        var lines = request.items().stream().map(line -> new OrderItem(line.productId(), line.quantity(),
                products.findById(line.productId()).getPrice())).toList();
        var order = new Order(UUID.randomUUID(), request.customerEmail(), request.catNames(), lines, Instant.now());
        return kafka.send(OrderEvents.TOPIC, order.getId(), OrderEvents.encode(order)).thenApply(result -> order.getId());
    }
}
