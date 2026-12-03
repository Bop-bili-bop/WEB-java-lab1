package com.example.spacecatsmarket.orders;

import com.example.spacecatsmarket.domain.Order;
import com.example.spacecatsmarket.persistence.OrderRepository;
import jakarta.validation.Valid;
import java.net.URI;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/orders")
@RequiredArgsConstructor
public class OrderController {
    private final OrderProducer producer;
    private final OrderRepository orders;

    @PostMapping
    public CompletableFuture<ResponseEntity<Void>> place(@RequestBody @Valid OrderRequest request) {
        return producer.sendOrder(request).thenApply(id -> ResponseEntity.accepted().location(URI.create("/orders/" + id)).build());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Order> get(@PathVariable UUID id) {
        return ResponseEntity.of(orders.findByOrderNumber(id));
    }

    @GetMapping("/bestsellers")
    public List<OrderRepository.Bestseller> bestsellers(@RequestParam(defaultValue="1970-01-01T00:00:00Z") Instant since) {
        return orders.bestsellers(since);
    }
}
