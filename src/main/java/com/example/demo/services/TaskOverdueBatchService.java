package com.example.demo.services;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.entities.Task;
import com.example.demo.repositories.TaskRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class TaskOverdueBatchService {

  private final TaskRepository taskRepository;
  private final AuditLogService auditLogService;

  @Transactional
  public void updateOverdueTasks() {
    LocalDateTime now = LocalDateTime.now();

    List<Task> overdueTasks =
        taskRepository.findTasksToUpdateOverdue(now);

    for (Task task : overdueTasks) {
        task.markAsOverdue();

        auditLogService.create(
            "SYSTEM",
            "UPDATE",
            "TASK",
            task.getId(),
            "期限超過タスク自動更新バッチにより、タスクを期限超過へ更新しました。"
        );
      }

    log.info("====================================");
    log.info("期限超過タスク自動更新バッチ開始");
    log.info("更新件数 : {}", overdueTasks.size());
    log.info("期限超過タスク自動更新バッチ終了");
    log.info("====================================");
  }
}