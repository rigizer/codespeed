package com.d208.cs.app.api;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication
@ComponentScan("com.d208.cs.common")
@ComponentScan("com.d208.cs.app.api")
public class CsAppApiApplication {

    public static void main(String[] args) {
        SpringApplication.run(CsAppApiApplication.class, args);
    }

}
