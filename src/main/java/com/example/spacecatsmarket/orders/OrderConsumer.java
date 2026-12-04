package com.example.spacecatsmarket.orders;

import com.example.spacecatsmarket.persistence.OrderRepository;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.apache.avro.generic.GenericRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class OrderConsumer {
    private final OrderRepository orders;

    @KafkaListener(topics = OrderEvents.TOPIC)
    @Transactional
    public void consumeOrder(GenericRecord event) {
        var order = OrderEvents.decode(event);
        if (orders.findByOrderNumber(UUID.fromString(order.getId())).isEmpty()) {
            orders.save(order);
        }
    }
}
