package com.example.order_service.service;

import com.example.order_service.model.entity.RetryableTask;
import com.example.order_service.model.enums.TaskStatus;
import com.example.order_service.repository.RetryableTaskRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class OutboxService {
    private final ObjectMapper objectMapper;
    private final RetryableTaskRepository retryableTaskRepository;
    private static final int DEFAULT_MAX_RETRIES = 3;

    /**
     * Сохраняет событие в outbox (в той же транзакции, что и заказ)
     */
    @Transactional
    public void saveEvent(String eventType, Object payload) {
        try {
            String payloadJson = objectMapper.writeValueAsString(payload);

            RetryableTask task = RetryableTask.builder()
                .type(eventType)
                .payload(payloadJson)
                .status(TaskStatus.PENDING)
                .retryTime(LocalDateTime.now())  // ✅ Доступно сразу
                .build();

            retryableTaskRepository.save(task);
            log.info("💾 Outbox event saved: {}", eventType);

        } catch (JsonProcessingException e) {
            log.error("Failed to serialize payload", e);
            throw new RuntimeException("Failed to serialize payload", e);
        }
    }

    /**
     * Получает задачи, у которых наступило время retry
     */
    @Transactional
    public List<RetryableTask> getPendingTasks() {
        return retryableTaskRepository.findPendingTasks();
    }

    /**
     * Помечает задачу как успешную
     */
    @Transactional
    public void markAsSent(UUID taskId) {
        RetryableTask task = retryableTaskRepository.findById(taskId)
            .orElseThrow(() -> new RuntimeException("Task not found: " + taskId));
        task.setStatus(TaskStatus.SENT);
        retryableTaskRepository.save(task);
        log.info("✅ Task {} marked as SENT", taskId);
    }

    /**
     * Помечает задачу как failed с ЭКСПОНЕНЦИАЛЬНОЙ задержкой
     */
    @Transactional
    public void markAsFailed(UUID taskId, String errorMessage, int maxRetries) {
        RetryableTask task = retryableTaskRepository.findById(taskId)
            .orElseThrow(() -> new RuntimeException("Task not found: " + taskId));

        // Увеличиваем счётчик попыток (используем version как retryCount)
        int newRetryCount = task.getVersion() != null ? task.getVersion() + 1 : 1;
        task.setVersion(newRetryCount);

        // ✅ ЭКСПОНЕНЦИАЛЬНАЯ ЗАДЕРЖКА: 2^(retryCount-1) минут
        // 1-я попытка: 1 минута, 2-я: 2 минуты, 3-я: 4 минуты, 4-я: 8 минут
        long delayMinutes = (long) Math.pow(2, newRetryCount - 1);
        LocalDateTime nextRetryTime = LocalDateTime.now().plusMinutes(delayMinutes);
        task.setRetryTime(nextRetryTime);

        if (newRetryCount >= maxRetries) {
            task.setStatus(TaskStatus.FAILED);
            log.error("❌ Task {} FAILED after {} retries. Error: {}",
                taskId, newRetryCount, errorMessage);
        } else {
            log.warn("⚠️ Task {} failed (attempt {}/{}). Next retry at: {}. Error: {}",
                taskId, newRetryCount, maxRetries, nextRetryTime, errorMessage);
        }

        retryableTaskRepository.save(task);
    }

    public void markAsFailed(UUID taskId, String errorMessage) {
        markAsFailed(taskId, errorMessage, DEFAULT_MAX_RETRIES);
    }


}
