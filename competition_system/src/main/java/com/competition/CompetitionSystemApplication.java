package com.competition;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 高校竞赛管理系统启动类
 */
@SpringBootApplication
@MapperScan("com.competition.mapper")
public class CompetitionSystemApplication {
    
    public static void main(String[] args) {
        SpringApplication.run(CompetitionSystemApplication.class, args);
        System.out.println("==============================================");
        System.out.println("===  高校竞赛管理系统启动成功！           ===");
        System.out.println("===  访问地址：http://localhost:8080      ===");
        System.out.println("===  默认管理员账号：admin / admin123     ===");
        System.out.println("===  默认学生账号：student1 / student123 ===");
        System.out.println("==============================================");
    }
}
