package com.zhinenggongdan;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.zhinenggongdan.mapper")
public class IntelligentTicketSystemApplication {
    public static void main(String[] args) {
        SpringApplication.run(IntelligentTicketSystemApplication.class, args);
    }
}
