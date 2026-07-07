package com.habitproof;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@EnableJpaAuditing
@SpringBootApplication
public class HabitproofApplication {

    public static void main(String[] args) {
        SpringApplication.run(HabitproofApplication.class, args);
    }
}
