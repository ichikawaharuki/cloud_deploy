package com.example.demo.constants;

import lombok.Getter;

@Getter
public enum Flash {
  SUCCESS(0, "success"),
  WARNING(1, "warning"),
  DANGER(2, "danger");

  private final Integer status;
  private final String alertType;

  private Flash(Integer status, String alertType) {
    this.status = status;
    this.alertType = alertType;
  }

  public String alertType() {
    return (new StringBuilder()).append("alert-").append(this.alertType).toString();
  }
}
