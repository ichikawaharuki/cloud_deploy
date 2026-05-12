package com.example.demo.forms;

import com.example.demo.entities.Task;
import lombok.Data;

import java.time.format.DateTimeFormatter;

@Data
public class EditTaskForm {
  private Integer id;
  private String title;
  private Integer taskStatus;
  private String startTime;
  private String dueTime;

  public static EditTaskForm factory(Task task) {
    var form = new EditTaskForm();

    form.id = task.getId();
    form.title = task.getTitle();
    form.taskStatus = task.getTaskStatus().getStatus();
    form.startTime = task.getStartTime().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);
    form.dueTime = task.getDueTime().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);

    return form;
  }
}
