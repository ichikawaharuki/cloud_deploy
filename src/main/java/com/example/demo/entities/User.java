package com.example.demo.entities;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import lombok.Getter;
import lombok.Setter;

// TODO: バリデーション

@Entity
@Table(name = "users")
@Getter
@Setter
public class User {
  @Getter
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Integer id;
  @Getter
  private String username;
  @Getter
  private String password;

  private Integer enabled;

  public static User factory() {
    var user = new User();
    return user;
  }

  public boolean isEnabled() {
    return (this.enabled == 0) ? false : true;
  }
}
