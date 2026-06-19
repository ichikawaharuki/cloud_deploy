package com.example.demo.validators;

import org.springframework.stereotype.Component;
import org.springframework.validation.Errors;
import org.springframework.validation.Validator;

import com.example.demo.forms.ChangePasswordForm;

@Component
public class ChangePasswordFormValidator implements Validator {

  @Override
  public boolean supports(Class<?> clazz) {
    return ChangePasswordForm.class.equals(clazz);
  }

  @Override
  public void validate(Object target, Errors errors) {
    ChangePasswordForm form = (ChangePasswordForm) target;

    if (form.getCurrentPassword() == null || form.getCurrentPassword().isBlank()) {
      errors.rejectValue("currentPassword", "required", "現在のパスワードを入力してください。");
    }

    if (form.getNewPassword() == null || form.getNewPassword().isBlank()) {
      errors.rejectValue("newPassword", "required", "新しいパスワードを入力してください。");
    }

    if (form.getNewPasswordConfirm() == null || form.getNewPasswordConfirm().isBlank()) {
      errors.rejectValue("newPasswordConfirm", "required", "確認用パスワードを入力してください。");
    }

    if (form.getNewPassword() != null && !form.getNewPassword().isBlank()
        && form.getNewPasswordConfirm() != null && !form.getNewPasswordConfirm().isBlank()
        && !form.getNewPassword().equals(form.getNewPasswordConfirm())) {
      errors.rejectValue("newPasswordConfirm", "mismatch", "新しいパスワードと確認用パスワードが一致しません。");
    }

    if (form.getNewPassword() != null && !form.getNewPassword().isBlank()
        && isWeakPassword(form.getNewPassword())) {
      errors.rejectValue("newPassword", "weak", "新しいパスワードは8文字以上で、英字と数字をそれぞれ1文字以上含めてください。");
    }
  }

  private boolean isWeakPassword(String password) {
    if (password.length() < 8) {
      return true;
    }

    if (!password.matches(".*[a-zA-Z].*")) {
      return true;
    }

    if (!password.matches(".*[0-9].*")) {
      return true;
    }

    return false;
  }
}