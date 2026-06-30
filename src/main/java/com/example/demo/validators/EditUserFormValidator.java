package com.example.demo.validators;

import org.springframework.stereotype.Component;
import org.springframework.validation.Errors;
import org.springframework.validation.Validator;

import com.example.demo.forms.EditUserForm;
import com.example.demo.repositories.UserRepository;

@Component
public class EditUserFormValidator implements Validator {

  private final UserRepository userRepository;

  public EditUserFormValidator(UserRepository userRepository) {
    this.userRepository = userRepository;
  }

  @Override
  public boolean supports(Class<?> clazz) {
    return EditUserForm.class.equals(clazz);
  }

  @Override
  public void validate(Object target, Errors errors) {
    EditUserForm form = (EditUserForm) target;

    if (form.getUsername() == null || form.getUsername().isBlank()) {
      errors.rejectValue("username", "required", "ユーザー名を入力してください。");
      return;
    }

    var existingUser = userRepository.findByUsername(form.getUsername());

    if (existingUser.isPresent()
        && !existingUser.get().getId().equals(form.getId())) {
      errors.rejectValue("username", "duplicate", "このユーザー名は既に使用されています。");
    }

    if (form.getEnabled() == null) {
      errors.rejectValue("enabled", "required", "有効状態を選択してください。");
    }
  }
}