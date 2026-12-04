package com.example.spacecatsmarket.orders;

import com.example.spacecatsmarket.domain.Order;
import com.example.spacecatsmarket.persistence.OrderRepository;
import java.util.UUID;
import java.time.Duration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import static org.assertj.core.api.Assertions.*;
import static org.awaitility.Awaitility.await;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties="spring.kafka.listener.auto-startup=true")
@AutoConfigureMockMvc
@ActiveProfiles("test")
@DirtiesContext
@EmbeddedKafka(partitions=1, topics="order-placed", bootstrapServersProperty="spring.kafka.bootstrap-servers")
class OrderFlowTest {
    @Autowired MockMvc mvc;
    @Autowired OrderRepository orders;
    @Autowired OrderConsumer consumer;

    @Test
    void postsAvroEventAndReadsPersistedOrderAfterDelivery() throws Exception {
        var pending = mvc.perform(post("/orders").contentType("application/json").content("""
                {"customerEmail":"pilot@example.com","catNames":["Luna","Orion"],"items":[
                    {"productId":"prd-star-yarn","quantity":2},{"productId":"prd-galaxy-milk","quantity":1}]}
                """)).andExpect(request().asyncStarted()).andReturn();
        String location = mvc.perform(asyncDispatch(pending)).andExpect(status().isAccepted())
                .andReturn().getResponse().getHeader("Location");
        UUID id = UUID.fromString(location.substring("/orders/".length()));
        await().atMost(Duration.ofSeconds(30)).until(() -> orders.findByOrderNumber(id).isPresent());
        Order order = orders.findByOrderNumber(id).orElseThrow();
        assertThat(order.getItems()).hasSize(2);
        assertThat(order.getCatNames()).containsExactly("Luna","Orion");
        assertThat(order.getTotalPrice()).isEqualByComparingTo("72.48");
        consumer.consumeOrder(OrderEvents.encode(order));
        mvc.perform(get(location)).andExpect(status().isOk()).andExpect(jsonPath("$.items.length()").value(2));
        mvc.perform(get("/orders/bestsellers")).andExpect(status().isOk())
                .andExpect(jsonPath("$[0].productId").value("prd-star-yarn"));
        mvc.perform(get("/cats")).andExpect(status().isOk()).andExpect(jsonPath("$[0]").value("Luna"));
        mvc.perform(get("/cats/products")).andExpect(status().isServiceUnavailable());
    }
}
