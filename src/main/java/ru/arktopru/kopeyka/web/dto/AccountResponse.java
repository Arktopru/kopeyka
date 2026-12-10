package ru.arktopru.kopeyka.web.dto;

import ru.arktopru.kopeyka.domain.Account;

import java.time.Instant;
import java.util.UUID;

public record AccountResponse(UUID id, String currency, String title, Instant createdAt) {

    public static AccountResponse from(Account account) {
        return new AccountResponse(
                account.getId(),
                account.getCurrency(),
                account.getTitle(),
                account.getCreatedAt()
        );
    }
}
