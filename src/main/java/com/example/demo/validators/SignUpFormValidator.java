package com.example.demo.validators;

import org.springframework.stereotype.Component;
import org.springframework.validation.Errors;
import org.springframework.validation.Validator;

import com.example.demo.forms.SignUpForm;

@Component
public class SignUpFormValidator implements Validator {

  @Override
  public boolean supports(Class<?> clazz) {
    return SignUpForm.class.equals(clazz);
  }

  @Override
  public void validate(Object target, Errors errors) {
    SignUpForm form = (SignUpForm) target;

    if (form.getUsername() == null || form.getUsername().isBlank()) {
      errors.rejectValue("username", "required", "ユーザー名を入力してください。");
    }

    if (form.getPassword() == null || form.getPassword().isBlank()) {
      errors.rejectValue("password", "required", "パスワードを入力してください。");
    }

    if (form.getPasswordConfirm() == null || form.getPasswordConfirm().isBlank()) {
      errors.rejectValue("passwordConfirm", "required", "パスワード確認を入力してください。");
    }

    if (form.getPassword() != null && !form.getPassword().isBlank()
        && form.getPasswordConfirm() != null && !form.getPasswordConfirm().isBlank()
        && !form.getPassword().equals(form.getPasswordConfirm())) {
      errors.rejectValue("passwordConfirm", "mismatch", "パスワードとパスワード確認が一致しません。");
    }

    if (form.getPassword() != null && !form.getPassword().isBlank()
        && isWeakPassword(form.getPassword())) {
      errors.rejectValue("password", "weak", "パスワードは8文字以上で、英字と数字をそれぞれ1文字以上含めてください。");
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