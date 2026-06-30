package com.example.demo.validators;

import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;

import org.springframework.stereotype.Component;
import org.springframework.validation.Errors;
import org.springframework.validation.Validator;

import com.example.demo.forms.EditTaskForm;
import com.example.demo.repositories.UserRepository;

@Component
public class EditTaskFormValidator implements Validator {

  private final UserRepository userRepository;

  public EditTaskFormValidator(UserRepository userRepository) {
    this.userRepository = userRepository;
  }

  @Override
  public boolean supports(Class<?> clazz) {
    return EditTaskForm.class.equals(clazz);
  }

  @Override
  public void validate(Object target, Errors errors) {
    EditTaskForm form = (EditTaskForm) target;

    if (form.getTitle() == null || form.getTitle().isBlank()) {
      errors.rejectValue("title", "required", "タスク内容を入力してください。");
    }

    if (form.getTitle() != null && form.getTitle().contains("XXXX")) {
      errors.rejectValue("title", "ngword1", "タイトルにXXXXは使用できません。");
    }

    if (form.getTitle() != null && form.getTitle().contains("YYYY")) {
      errors.rejectValue("title", "ngword2", "タイトルにYYYYは使用できません。");
    }

    if (form.getTaskStatus() == null) {
      errors.rejectValue("taskStatus", "required", "ステータスを選択してください。");
    }

    if (form.getStartTime() == null || form.getStartTime().isBlank()) {
      errors.rejectValue("startTime", "required", "開始日時を入力してください。");
    }

    if (form.getDueTime() == null || form.getDueTime().isBlank()) {
      errors.rejectValue("dueTime", "required", "期限日時を入力してください。");
    }

    if (form.getPriority() == null || form.getPriority().isBlank()) {
      errors.rejectValue("priority", "required", "優先度を選択してください。");
    }

    LocalDateTime startTime = null;
    LocalDateTime dueTime = null;

    if (form.getStartTime() != null && !form.getStartTime().isBlank()) {
      try {
        startTime = LocalDateTime.parse(form.getStartTime());
      } catch (DateTimeParseException e) {
        errors.rejectValue("startTime", "invalid", "開始日時の形式が正しくありません。");
      }
    }

    if (form.getDueTime() != null && !form.getDueTime().isBlank()) {
      try {
        dueTime = LocalDateTime.parse(form.getDueTime());
      } catch (DateTimeParseException e) {
        errors.rejectValue("dueTime", "invalid", "期限日時の形式が正しくありません。");
      }
    }

    if (startTime != null && dueTime != null && dueTime.isBefore(startTime)) {
      errors.rejectValue("dueTime", "invalid", "期限日時は開始日時以降を指定してください。");
    }

    if (form.getAssigneeId() != null) {
      var assignee = userRepository.findById(form.getAssigneeId());

      if (assignee.isEmpty() || !assignee.get().isEnabled()) {
        errors.rejectValue("assigneeId", "invalid", "有効な担当者を選択してください。");
      }
    }
  }
}