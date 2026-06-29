package com.example.demo.entities;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;

import com.example.demo.constants.TaskStatus;
import com.example.demo.forms.CreateTaskForm;
import com.example.demo.forms.EditTaskForm;

import lombok.Getter;

// TODO: バリデーション

@Entity
@Table(name = "tasks")
public class Task {
  @Getter
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Integer id;
  @Getter
  private String title;
  @Getter
  private TaskStatus taskStatus;
  @Getter
  private LocalDateTime startTime;
  @Getter
  private LocalDateTime dueTime;
  @Getter
  private LocalDateTime createdAt;
  @Getter
  private LocalDateTime updatedAt;
  @Getter
  private String priority;
  @Getter
  private Integer userId;
  @Getter
  private Integer assigneeId;
  @Getter
  @Transient
  private String assigneeName;

  public static Task factory(CreateTaskForm createTaskForm, Integer userId) {
    var task = new Task();

    task.title = createTaskForm.getTitle();
    task.priority = createTaskForm.getPriority();
    task.taskStatus = TaskStatus.NOT_STARTED;
    task.startTime = LocalDateTime.parse(createTaskForm.getStartTime());
    task.dueTime = LocalDateTime.parse(createTaskForm.getDueTime());

    var now = LocalDateTime.now();
    task.createdAt = now;
    task.updatedAt = now;
    
    task.userId = userId;
    task.assigneeId = createTaskForm.getAssigneeId();

    
    return task;
  }

  public static Task factory(Task task, EditTaskForm editTaskForm) {
    task.title = editTaskForm.getTitle();
    task.priority = editTaskForm.getPriority();
    task.taskStatus = TaskStatus.convertFromStatus(editTaskForm.getTaskStatus());
    task.startTime = LocalDateTime.parse(editTaskForm.getStartTime(), DateTimeFormatter.ISO_LOCAL_DATE_TIME);
    task.dueTime = LocalDateTime.parse(editTaskForm.getDueTime(), DateTimeFormatter.ISO_LOCAL_DATE_TIME);
    task.assigneeId = editTaskForm.getAssigneeId();
    task.updatedAt = LocalDateTime.now();

    return task;
  }

  public String startTime() {
    return strftime(this.startTime);
  }

  public String dueTime() {
    return strftime(this.dueTime);
  }

  public String createdAt() {
    return strftime(this.createdAt);
  }

  public String updatedAt() {
    return strftime(this.updatedAt);
  }

  public void setAssigneeName(String assigneeName) {
    this.assigneeName = assigneeName;
  }

  public void markAsOverdue() {
    this.taskStatus = TaskStatus.OVERDUE;
    this.updatedAt = LocalDateTime.now();
  }
  
  public boolean isOverdue() {
    if (this.dueTime == null) {
      return false;
    }

    if (this.taskStatus == TaskStatus.DONE) {
      return false;
    }
    
    return LocalDateTime.now().isAfter(this.dueTime);
  }

  public boolean isDueSoon() {
    if (this.dueTime == null) {
      return false;
    }

    if (this.taskStatus == TaskStatus.DONE) {
      return false;
    }

    var now = LocalDateTime.now();

    return !now.isAfter(this.dueTime) && this.dueTime.isBefore(now.plusDays(3));
  }

  private String strftime(LocalDateTime localDateTime) {
    if (localDateTime == null) {
      return "";
    }

    return localDateTime.format(DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm:ss"));
  }
}
