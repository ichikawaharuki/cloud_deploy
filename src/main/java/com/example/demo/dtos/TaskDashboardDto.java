package com.example.demo.dtos;

import java.util.List;

import com.example.demo.entities.Task;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class TaskDashboardDto {

  private long notStartedCount;
  private long inProgressCount;
  private long completedCount;
  private long overdueCount;
  private List<Task> recentTasks;
}