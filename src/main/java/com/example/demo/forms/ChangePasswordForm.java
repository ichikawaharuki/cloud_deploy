package com.example.demo.forms;

import lombok.Data;

@Data
public class ChangePasswordForm {
  private String currentPassword;
  private String newPassword;
  private String newPasswordConfirm;
}
