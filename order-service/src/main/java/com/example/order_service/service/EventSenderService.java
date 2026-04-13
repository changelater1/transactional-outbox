package com.example.order_service.service;

import com.example.order_service.model.entity.RetryableTask;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Service;

import java.util.concurrent.CompletableFuture;

@Service
@RequiredArgsConstructor
@Slf4j
public class EventSenderService {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    @Value("${outbox.topic.orders:order-events}")
    private String ordersTopic;

    public void send(RetryableTask task) {
        log.info("📤 Sending event to Kafka: {} with payload: {}",
            task.getType(), task.getPayload());

        String key = task.getId().toString();

        CompletableFuture<SendResult<String, Object>> future =
            kafkaTemplate.send(ordersTopic, key, task.getPayload());

        future.whenComplete((result, ex) -> {
            if (ex == null) {
                log.info("✅ Event sent to topic: {}, partition: {}, offset: {}",
                    result.getRecordMetadata().topic(),
                    result.getRecordMetadata().partition(),
                    result.getRecordMetadata().offset());
            } else {
                log.error("❌ Failed to send event to Kafka", ex);
                throw new RuntimeException("Kafka send failed", ex);
            }
        });
    }
}
