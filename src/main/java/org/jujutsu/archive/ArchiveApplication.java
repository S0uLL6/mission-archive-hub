package org.jujutsu.archive;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Точка входа архивного веб-хаба.
 * Запускает встроенный Tomcat, поднимает контекст Spring и инициализирует БД.
 */
@SpringBootApplication
public class ArchiveApplication {

    public static void main(String[] args) {
        SpringApplication.run(ArchiveApplication.class, args);
    }
}
