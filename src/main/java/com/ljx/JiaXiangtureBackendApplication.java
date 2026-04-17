package com.ljx;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.EnableAspectJAutoProxy;

@SpringBootApplication
@MapperScan("com.ljx.mapper")
@EnableAspectJAutoProxy(proxyTargetClass = true)
public class JiaXiangtureBackendApplication {

    public static void main(String[] args) {
        SpringApplication.run(JiaXiangtureBackendApplication.class, args);
    }

}
