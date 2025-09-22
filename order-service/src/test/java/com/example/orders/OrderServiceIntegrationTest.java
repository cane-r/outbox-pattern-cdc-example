package com.example.orders;


import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.common.serialization.StringSerializer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.core.ProducerFactory;
import org.springframework.kafka.support.serializer.JsonSerializer;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.KafkaContainer;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;

import com.example.orders.entities.Order;
import com.example.orders.entities.OrderStatus;
import com.example.orders.models.Payload;
import com.example.orders.repositories.OrderRepository;

@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
@DirtiesContext
class OrderServiceIntegrationTest {

    @Container
    private static KafkaContainer kafka = new KafkaContainer(DockerImageName.parse("confluentinc/cp-kafka:7.8.0")
        .asCompatibleSubstituteFor("confluentinc/cp-kafka"))
        .withKraft()
        .withImagePullPolicy(image -> false);

    @Container
    private static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:15-alpine")
        .withDatabaseName("orders")
        .withUsername("test")
        .withPassword("test");

    @DynamicPropertySource
    static void configureTestProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.kafka.bootstrap-servers", kafka::getBootstrapServers);
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }

    @Autowired
    private OrderRepository orderRepository;

    private KafkaTemplate<String, Payload> kafkaTemplate;

    //@AfterEach
    void close() {
        kafka.close();
        kafka.stop();
        postgres.close();
        postgres.stop();
    }

    @BeforeEach
    void setupKafkaTemplate() {
        Map<String, Object> configs = new HashMap<>();
        configs.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, kafka.getBootstrapServers());
        configs.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
        configs.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, JsonSerializer.class);

        ProducerFactory<String, Payload> producerFactory = new DefaultKafkaProducerFactory<>(configs);
        kafkaTemplate = new KafkaTemplate<>(producerFactory);
    }

    @Test
    void whenPaymentCreated_thenOrderIsMarkedPaid() throws Exception {
        Order order = new Order(1L,"1L");
        final Order order2 = orderRepository.saveAndFlush(order);

        Payload payload = new Payload(order2.getId(), order2.getUserId());
        payload.setReason("reason");

        kafkaTemplate.send("PaymentCreated", payload);

        await()
            .pollInterval(Duration.ofSeconds(1))
            .atMost(Duration.ofSeconds(5))
            .untilAsserted(() -> {
                Optional<Order> updated = orderRepository.findById(order2.getId());
                assertThat(updated).isPresent();
                assertThat(updated.get().getOrderStatus()).isEqualTo(OrderStatus.PAID);
        });
    }

    @Test
    void whenPaymentFailed_thenOrderIsMarkedFailed() throws Exception {
        Order order = new Order(1L,"1L");
        Order order2 = orderRepository.saveAndFlush(order);

        Payload payload = new Payload(order2.getId(), order2.getUserId());

        // when
        kafkaTemplate.send("PaymentFailed", payload);

        await()
            .pollInterval(Duration.ofSeconds(1))
            .atMost(Duration.ofSeconds(5))
            .untilAsserted(() -> {
                Optional<Order> updated = orderRepository.findById(order2.getId());
                assertThat(updated).isPresent();
                assertThat(updated.get().getOrderStatus()).isEqualTo(OrderStatus.FAILED);
        });
    }
}
