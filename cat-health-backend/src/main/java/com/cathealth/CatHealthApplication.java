package com.cathealth;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class CatHealthApplication {

    public static void main(String[] args) {
        SpringApplication.run(CatHealthApplication.class, args);
        System.out.println("=================================");
        System.out.println("猫咪健康管理系统启动成功！");
        System.out.println("Swagger文档地址: http://localhost:8080/swagger-ui.html");
        System.out.println("=================================");
    }
}
