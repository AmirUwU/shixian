package com.shixian;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.shixian.mapper")
public class ShixianApplication {

    public static void main(String[] args) {
        SpringApplication.run(ShixianApplication.class, args);
    }
}
