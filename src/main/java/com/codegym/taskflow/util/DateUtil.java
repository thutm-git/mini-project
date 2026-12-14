package com.codegym.taskflow.util;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;

public final class DateUtil {
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("dd/MM/uuuu")
            .withResolverStyle(ResolverStyle.STRICT);

    private DateUtil() {
    }

    public static LocalDate parse(String text) {
        return LocalDate.parse(text.trim(), FORMATTER);
    }

    public static String format(LocalDate date) {
        return date.format(FORMATTER);
    }
}
