package com.software.collegeinternshipmanagementsystem;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 高校实习管理系统主应用类
 */
@SpringBootApplication(exclude = {
    cn.hutool.extra.spring.SpringUtil.class
})
public class CollegeInternshipManagementSystemApplication {

    public static void main(String[] args) {
        SpringApplication.run(CollegeInternshipManagementSystemApplication.class, args);
    }

}
