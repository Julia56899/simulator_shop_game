package org.example;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

// @SpringBootApplication включает три вещи сразу:
// 1) автоконфигурацию Spring Boot (он сам настраивает Tomcat, JPA, H2 и т.д.)
// 2) сканирование компонентов в пакете
// 3) возможность запускать приложение как обычный main
@SpringBootApplication
public class ShopGameApplication {

    public static void main(String[] args) {
        // SpringApplication.run запускает встроенный сервер и поднимает все бины.
        SpringApplication.run(ShopGameApplication.class, args);
    }
}