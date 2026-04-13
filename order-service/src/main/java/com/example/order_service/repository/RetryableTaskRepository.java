package com.example.order_service.repository;

import com.example.order_service.model.entity.RetryableTask;
import com.example.order_service.model.enums.TaskStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public interface RetryableTaskRepository extends JpaRepository<RetryableTask, UUID> {

    @Query("""
        SELECT t FROM RetryableTask t
        WHERE t.status = :status
        AND t.retryTime <= :now
        """)
    List<RetryableTask> findPendingTasks(LocalDateTime now, TaskStatus status);

    default List<RetryableTask> findPendingTasks() {
        return findPendingTasks(LocalDateTime.now(), TaskStatus.PENDING);
    }

}
