package com.example.spacecatsmarket.orders;

import com.example.spacecatsmarket.domain.Order;
import com.example.spacecatsmarket.domain.OrderItem;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.apache.avro.Schema;
import org.apache.avro.generic.GenericData;
import org.apache.avro.generic.GenericRecord;

final class OrderEvents {
    static final String TOPIC = "order-placed";
    private static final Schema SCHEMA = schema();
    private static Schema schema() {
        try (var input = OrderEvents.class.getResourceAsStream("/avro/order-placed.avsc")) {
            return new Schema.Parser().parse(input);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    static GenericRecord encode(Order order) {
        var event = new GenericData.Record(SCHEMA);
        event.put("orderId", order.getId());
        event.put("customerEmail", order.getCustomerEmail());
        event.put("catNames", order.getCatNames());
        event.put("createdAt", order.getCreatedAt().toEpochMilli());
        event.put("total", order.getTotalPrice().toPlainString());
        event.put("items", order.getItems().stream().map(item -> {
            var line = new GenericData.Record(SCHEMA.getField("items").schema().getElementType());
            line.put("productId", item.getProductId());
            line.put("quantity", item.getQuantity());
            line.put("unitPrice", item.getUnitPrice().toPlainString());
            return line;
        }).toList());
        return event;
    }

    static Order decode(GenericRecord event) {
        var cats = ((List<?>) event.get("catNames")).stream().map(Object::toString).toList();
        var items = ((List<?>) event.get("items")).stream().map(GenericRecord.class::cast)
                .map(line -> new OrderItem(line.get("productId").toString(), (int) line.get("quantity"),
                        new BigDecimal(line.get("unitPrice").toString()))).toList();
        var order = new Order(UUID.fromString(event.get("orderId").toString()), event.get("customerEmail").toString(),
                cats, items, Instant.ofEpochMilli((long) event.get("createdAt")));
        if (order.getTotalPrice().compareTo(new BigDecimal(event.get("total").toString())) != 0) {
            throw new IllegalArgumentException("Order total differs from its lines");
        }
        return order;
    }
}
