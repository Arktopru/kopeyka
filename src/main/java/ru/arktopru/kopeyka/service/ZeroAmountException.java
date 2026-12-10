package ru.arktopru.kopeyka.service;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Проводка на ноль — это шум в журнале и соблазн «тихой» корректировки.
 * Запрещаем и на уровне сервиса (быстрый 400), и на уровне БД (CHECK).
 */
@ResponseStatus(HttpStatus.BAD_REQUEST)
public class ZeroAmountException extends RuntimeException {

    public ZeroAmountException() {
        super("Сумма проводки не может быть нулевой");
    }
}
