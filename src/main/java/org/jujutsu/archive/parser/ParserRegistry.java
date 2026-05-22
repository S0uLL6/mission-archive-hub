package org.jujutsu.archive.parser;

import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Реестр парсеров. Spring автоматически собирает все бины-реализации
 * MissionParser и инжектит их сюда — добавление нового формата сводится
 * к созданию класса с @Component, существующий код менять не надо.
 */
@Component
public class ParserRegistry {

    private final List<MissionParser> parsers;

    public ParserRegistry(List<MissionParser> parsers) {
        this.parsers = parsers;
    }

    /** Возвращает первый парсер, поддерживающий файл с таким именем. */
    public MissionParser getParser(String filename) {
        return parsers.stream()
                .filter(p -> p.supports(filename))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                        "Неподдерживаемый формат файла: " + filename));
    }
}
