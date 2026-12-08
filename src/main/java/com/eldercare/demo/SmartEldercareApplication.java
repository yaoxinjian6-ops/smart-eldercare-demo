package com.eldercare.demo;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.eldercare.demo.mapper")
public class SmartEldercareApplication {

    public static void main(String[] args) {
        SpringApplication.run(SmartEldercareApplication.class, args);
    }
}
