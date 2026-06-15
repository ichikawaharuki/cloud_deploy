package com.example.demo.forms;

import jakarta.validation.constraints.Pattern;

import lombok.Data;



@Data
public class CreateTaskForm {
  @Pattern(regexp = "^(?!.*XXXX).*$", message = "{ngword1_check}")
  @Pattern(regexp = "^(?!.*YYYY).*$", message = "{ngword2_check}")
  private String title;
  private String startTime;
  private String dueTime;
  private String priority;
  private Integer assigneeId;
}
