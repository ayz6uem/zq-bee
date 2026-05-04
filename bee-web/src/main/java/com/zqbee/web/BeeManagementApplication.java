package com.zqbee.web;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication(scanBasePackages = {"com.zqbee"})
@MapperScan("com.zqbee.dao.mapper")
@EnableScheduling
public class BeeManagementApplication {

    public static void main(String[] args) {
        SpringApplication.run(BeeManagementApplication.class, args);
    }
}
