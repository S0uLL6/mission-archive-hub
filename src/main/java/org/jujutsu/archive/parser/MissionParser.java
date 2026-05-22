package org.jujutsu.archive.parser;

import org.jujutsu.archive.model.Mission;

import java.io.InputStream;

/**
 * Контракт парсера одного формата файла. ParserRegistry перебирает все
 * зарегистрированные парсеры и выбирает первый, у которого supports(name)
 * вернёт true для имени загруженного файла.
 *
 * В отличие от ЛР1/ЛР2 парсеры теперь работают с InputStream, а не с File:
 * в веб-контексте файл приходит из multipart-запроса и не лежит на диске.
 */
public interface MissionParser {

    /** Считывает поток и собирает Mission (заполняя поля сеттерами). */
    Mission parse(InputStream input) throws Exception;

    /** Может ли парсер разобрать файл. Проверка по имени/расширению. */
    boolean supports(String filename);

    /** Имя формата (json/xml/yaml/txt/log) — пишется в Mission#sourceFormat. */
    String formatName();
}
