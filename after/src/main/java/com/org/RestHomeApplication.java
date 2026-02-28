package com.org;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.org.after.mapper")
public class RestHomeApplication {
    public static void main(String[] args) {
        SpringApplication.run(RestHomeApplication.class, args);
    }
}
