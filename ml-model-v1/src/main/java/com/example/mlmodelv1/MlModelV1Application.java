package com.example.mlmodelv1;

import com.example.mlmodelv1.config.MlModelProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

/**
 * Main application class for ML Model Service.
 * All configuration properties are registered centrally here.
 */
@SpringBootApplication
@EnableConfigurationProperties(MlModelProperties.class)
public class MlModelV1Application {

    public static void main(String[] args) {
        SpringApplication.run(MlModelV1Application.class, args);
    }
}
