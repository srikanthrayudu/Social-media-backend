package com.example.commentservice;

import com.example.commentservice.infrastructure.config.CommentServiceProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

/**
 * Comment Service Application.
 * Uses @EnableConfigurationProperties to explicitly register all configuration properties classes.
 */
@SpringBootApplication
@EnableConfigurationProperties({
        CommentServiceProperties.class
})
public class CommentServiceApplication {

  public static void main(String[] args) {
    SpringApplication.run(CommentServiceApplication.class, args);
  }

}
