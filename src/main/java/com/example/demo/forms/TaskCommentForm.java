package com.example.demo.forms;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TaskCommentForm {

    @NotBlank(message = "コメントを入力してください")
    @Size(max = 1000, message = "コメントは1000文字以内で入力してください")
    private String comment;
}