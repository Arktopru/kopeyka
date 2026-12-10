package ru.arktopru.kopeyka.web.dto;

import ru.arktopru.kopeyka.domain.LedgerEntry;

import java.time.Instant;
import java.util.UUID;

public record EntryResponse(
        Long id,
        UUID accountId,
        long amount,
        String txnId,
        String description,
        Instant createdAt
) {

    public static EntryResponse from(LedgerEntry entry) {
        return new EntryResponse(
                entry.getId(),
                entry.getAccount().getId(),
                entry.getAmount(),
                entry.getTxnId(),
                entry.getDescription(),
                entry.getCreatedAt()
        );
    }
}
