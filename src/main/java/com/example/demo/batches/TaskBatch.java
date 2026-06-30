package com.example.demo.batches;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.example.demo.services.TaskOverdueBatchService;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class TaskBatch {

  private final TaskOverdueBatchService taskOverdueBatchService;

  @Scheduled(cron = "0 0 0 * * *", zone = "Asia/Tokyo")
  public void updateOverdueTasks() {
    taskOverdueBatchService.updateOverdueTasks();
  }
}