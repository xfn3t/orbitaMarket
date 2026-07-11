package ru.bauman.orbitamarket.orders;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class OrbitaMarketOrdersApplication {
    public static void main(String[] args) {
        SpringApplication.run(OrbitaMarketOrdersApplication.class, args);
    }
}
