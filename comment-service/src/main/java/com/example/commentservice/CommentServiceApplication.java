package com.example.commentservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

/**
 * Comment Service Application.
 * Uses @ConfigurationPropertiesScan to automatically discover and register
 * all @ConfigurationProperties classes in this package.
 */
@SpringBootApplication
@ConfigurationPropertiesScan
public class CommentServiceApplication {

  public static void main(String[] args) {
    SpringApplication.run(CommentServiceApplication.class, args);
  }

}
