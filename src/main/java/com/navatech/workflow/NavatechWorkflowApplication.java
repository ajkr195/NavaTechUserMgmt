package com.navatech.workflow;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
public class NavatechWorkflowApplication {

    public static void main(String[] args) {
        SpringApplication.run(NavatechWorkflowApplication.class, args);
    }
}
