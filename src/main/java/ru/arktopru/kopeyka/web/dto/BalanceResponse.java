package ru.arktopru.kopeyka.web.dto;

import java.util.UUID;

public record BalanceResponse(UUID accountId, long balance) {
}
