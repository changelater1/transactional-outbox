package com.example.order_service.scheduler;

import com.example.order_service.model.entity.RetryableTask;
import com.example.order_service.service.EventSenderService;
import com.example.order_service.service.OutboxService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class OutboxScheduler {

    private final OutboxService outboxService;
    private final EventSenderService eventSenderService;

    private static final int MAX_RETRIES = 3;

    @Scheduled(fixedRateString = "${outbox.scheduler.fixed-rate:10000}")
    @Transactional
    public void processPendingEvents() {
        log.info("🔄 Starting outbox processing...");

        List<RetryableTask> pendingTasks = outboxService.getPendingTasks();
        log.info("📋 Found {} pending tasks", pendingTasks.size());

        if (pendingTasks.isEmpty()) {
            log.info("✅ No pending tasks");
            return;
        }

        int successCount = 0;
        int failCount = 0;

        for (RetryableTask task : pendingTasks) {
            try {
                log.info("⚙️ Processing task: {} for {}", task.getType(), task.getId());

                eventSenderService.send(task);
                outboxService.markAsSent(task.getId());
                successCount++;

            } catch (Exception e) {
                log.error("❌ Failed to process task: {}", task.getId(), e);

                outboxService.markAsFailed(
                    task.getId(),
                    e.getMessage(),
                    MAX_RETRIES
                );
                failCount++;
            }
        }

        log.info("✅ Outbox processing completed: {} success, {} failed",
            successCount, failCount);
    }
}
