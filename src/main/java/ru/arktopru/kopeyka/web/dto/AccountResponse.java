package ru.arktopru.kopeyka.web.dto;

import ru.arktopru.kopeyka.domain.Account;

import java.time.Instant;
import java.util.UUID;

/**
 *
 * @param id
 * @param currency
 * @param title
 * @param createdAt
 */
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
