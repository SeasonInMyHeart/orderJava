package com.family.ordering;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.scheduling.annotation.EnableAsync;

@MapperScan("com.family.ordering.mapper")
@ConfigurationPropertiesScan
@EnableAsync
@SpringBootApplication
public class FamilyOrderingApplication {

    public static void main(String[] args) {
        SpringApplication.run(FamilyOrderingApplication.class, args);
        System.out.println("启动成功！！");
    }
}
