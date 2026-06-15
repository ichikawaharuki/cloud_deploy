package com.example.demo;

import javax.sql.DataSource;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.provisioning.JdbcUserDetailsManager;
import org.springframework.security.provisioning.UserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

  @Autowired
  private DataSource dataSource;

  @Bean
  public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

    http.authorizeHttpRequests(authorize -> authorize
      .requestMatchers("/login", "/signup", "/css/**", "/js/**").permitAll()
    
      // ユーザー管理は管理者のみ
      .requestMatchers("/users/**").hasRole("ADMIN")

      // タスク機能はログインユーザーなら利用可
      .requestMatchers("/tasks/**").hasAnyRole("ADMIN", "USER")

      .anyRequest().authenticated()
    );

    http.formLogin(form -> {
      form.loginPage("/login").defaultSuccessUrl("/").permitAll();
    });

    return http.build();

  }

  @Bean
  public UserDetailsManager userDetailsManager() {
    JdbcUserDetailsManager user = new JdbcUserDetailsManager(this.dataSource);

    // ユーザ登録用
    // user.createUser(makeUser("taro", "taropass", "USER"));

    return user;
  }

  private UserDetails makeUser(String user, String pass, String role) {
    return User.withUsername(user)
        .password(PasswordEncoderFactories.createDelegatingPasswordEncoder().encode(pass))
        .roles(role).build();
  }

}
