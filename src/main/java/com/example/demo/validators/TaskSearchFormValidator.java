package com.example.demo.validators;

import org.springframework.stereotype.Component;
import org.springframework.validation.Errors;
import org.springframework.validation.Validator;

import com.example.demo.forms.TaskSearchForm;
import com.example.demo.repositories.UserRepository;

@Component
public class TaskSearchFormValidator implements Validator {

  private final UserRepository userRepository;

  public TaskSearchFormValidator(UserRepository userRepository) {
    this.userRepository = userRepository;
  }

  @Override
  public boolean supports(Class<?> clazz) {
    return TaskSearchForm.class.equals(clazz);
  }

  @Override
  public void validate(Object target, Errors errors) {

    TaskSearchForm form = (TaskSearchForm) target;

    if (form.getKeyword() != null
        && form.getKeyword().length() > 100) {

      errors.rejectValue(
          "keyword",
          "length",
          "キーワードは100文字以内で入力してください。");
    }

    if (form.getAssigneeId() != null) {

      var user = userRepository.findById(form.getAssigneeId());

      if (user.isEmpty()) {
        errors.rejectValue(
            "assigneeId",
            "invalid",
            "担当者が存在しません。");
      }
    }
  }
}