package org.jujutsu.archive.report;

/** Утилита форматирования: 1234567 → "1 234 567 ¥". */
final class Money {
    private Money() {}
    static String format(long value) {
        return String.format("%,d ¥", value).replace(',', ' ');
    }
}
