package com.example.demo.forms;

import lombok.Data;

@Data
public class EditUserForm {
  private Integer id;
  private String username;
  private Integer enabled;
}
