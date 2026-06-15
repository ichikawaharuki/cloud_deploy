package com.example.demo.forms;

import java.time.format.DateTimeFormatter;

import com.example.demo.entities.Task;

import lombok.Data;

@Data
public class EditTaskForm {
  private Integer id;
  private String title;
  private Integer taskStatus;
  private String startTime;
  private String dueTime;
  private String priority;
  private Integer assigneeId;

  public static EditTaskForm factory(Task task) {
    var form = new EditTaskForm();

    form.id = task.getId();
    form.title = task.getTitle();
    form.taskStatus = task.getTaskStatus().getStatus();
    form.startTime = task.getStartTime().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);
    form.dueTime = task.getDueTime().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);
    form.priority = task.getPriority();
    form.assigneeId = task.getAssigneeId();

    return form;
  }
}
