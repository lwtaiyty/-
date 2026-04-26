package com.yunnan.employment;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 云南省企业就业失业数据采集系统 - 主启动类
 * 
 * @author 软工第六组
 * @date 2026-04-26
 */
@SpringBootApplication
public class EmploymentApplication {

    public static void main(String[] args) {
        SpringApplication.run(EmploymentApplication.class, args);
        System.out.println("===========================================");
        System.out.println("  云南省企业就业失业数据采集系统 启动成功!");
        System.out.println("  访问地址: http://localhost:8080/employment");
        System.out.println("===========================================");
    }
}
