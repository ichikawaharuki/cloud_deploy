package com.example.demo.beans;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import nz.net.ultraq.thymeleaf.layoutdialect.LayoutDialect;

/**
 * Thymeleaf Layout Dialect の有効化
 * cf. https://ultraq.github.io/thymeleaf-layout-dialect/getting-started/
 */
@Configuration
public class ThymeleafDialects {
  @Bean
  public LayoutDialect layoutDialect() {
    return new LayoutDialect();
  }
}
