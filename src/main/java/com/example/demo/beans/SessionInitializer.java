package com.example.demo.beans;

import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletException;
import jakarta.servlet.SessionTrackingMode;
import org.springframework.boot.web.servlet.ServletContextInitializer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Collections;

/**
 * URL に jsessionid を付与する形によるセッション管理を無効化し、Cookie のみとする
 * Cookie が存在しない状態での初回 POST → / へのリダイレクトが、必ず失敗してしまうため、その対策として
 * cf. https://qiita.com/syukai/items/92d7dfc22b6ac34f9b87
 * cf. https://www.glamenv-septzen.net/view/1093
 */
@Configuration
public class SessionInitializer {
  @Bean
  public ServletContextInitializer servletContextInitializer() {
    return new ServletContextInitializer() {
      @Override
      public void onStartup(ServletContext servletContext) throws ServletException {
        servletContext.setSessionTrackingModes(Collections.singleton(SessionTrackingMode.COOKIE));
      }
    };
  }
}
