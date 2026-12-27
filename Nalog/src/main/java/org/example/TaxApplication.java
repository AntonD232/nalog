package org.example;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class TaxApplication {
    public static void main(String[] args) {
        SpringApplication.run(TaxApplication.class, args);
        System.out.println("""
        \n=========================================
        🧼 АИС "Веб-модуль для налоговой инспекции: учет объектов налогообложения физлиц" запущена!
        Доступно по адресу: http://localhost:8080/login.html
        📋 Данные для входа:
        - admin / Test123! (Администратор)
        - inspector1 / Test123! (Инспектор)
        - calculator1 / Test123! (Специалист)
        =========================================
        """);
    }
}
