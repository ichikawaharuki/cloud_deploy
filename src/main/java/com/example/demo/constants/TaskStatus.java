package com.example.demo.constants;

import java.util.ArrayList;
import java.util.Arrays;

import lombok.Getter;

@Getter
public enum TaskStatus {
  NOT_STARTED(0, "Not Started", "warning"),
  IN_PROGRESS(1, "In Progress", "primary"),
  DONE(2, "Done", "dark"),
  OVERDUE(3, "Overdue", "danger");

  private final Integer status;
  private final String label;
  private final String badgeType;

  private TaskStatus(Integer status, String label, String badgeType) {
    this.status = status;
    this.label = label;
    this.badgeType = badgeType;
  }

  public static ArrayList<TaskStatus> list() {
   return new ArrayList<>(Arrays.asList(NOT_STARTED, IN_PROGRESS, DONE, OVERDUE));
  }

  public static TaskStatus convertFromStatus(Integer status) {
    return TaskStatus.list()
                     .stream()
                     .filter(taskStatus -> taskStatus.status == status)
                     .findFirst()
                     .orElse(TaskStatus.NOT_STARTED);
  }

  public String badgeType() {
    return (new StringBuilder()).append("text-bg-").append(this.badgeType).toString();
  }

  public boolean isEqual(TaskStatus taskStatus) {
    return this.status == taskStatus.getStatus();
  }
}
