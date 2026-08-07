package com.yrelis.coffeebar;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class YrelisCoffeeBarApplication {

    public static void main(String[] args) {
        SpringApplication.run(YrelisCoffeeBarApplication.class, args);
        System.out.println("backend corriendo");
    }
}
