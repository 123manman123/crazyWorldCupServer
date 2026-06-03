package com.crazyworldcup.server;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@MapperScan("com.crazyworldcup.server.mapper")
@SpringBootApplication
public class CrazyWorldCupServerApplication {

    public static void main(String[] args) {
        SpringApplication.run(CrazyWorldCupServerApplication.class, args);
    }
}
