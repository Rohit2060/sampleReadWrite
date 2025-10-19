package org.rohit.samplecode;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;

@SpringBootApplication
public class App {
    public static void main(String[] args) {
        ConfigurableApplicationContext ctx = SpringApplication.run(App.class, args);
        // Print a small message to help verify the jar started when running manually
        System.out.println("Application started. Health: GET http://localhost:8080/api/excel/health");
    }
}
