package com.pm.mediaservice;

import com.pm.mediaservice.config.MediaAuthProperties;
import com.pm.mediaservice.config.MediaServiceProperties;
import com.pm.mediaservice.config.VideoUploadProperties;
import org.springframework.amqp.rabbit.annotation.EnableRabbit;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Media Service Application.
 * Uses @EnableConfigurationProperties to explicitly register all configuration properties classes.
 * Uses @EnableScheduling for Duration-based cache cleanup and scaling.
 */
@SpringBootApplication
@EnableScheduling
@EnableConfigurationProperties({
        MediaServiceProperties.class,
        MediaAuthProperties.class,
        VideoUploadProperties.class
})
@EnableRabbit
public class MediaServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(MediaServiceApplication.class, args);
    }

}
