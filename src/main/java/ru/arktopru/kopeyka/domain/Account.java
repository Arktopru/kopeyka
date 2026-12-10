package ru.arktopru.kopeyka.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.UuidGenerator;

import java.time.Instant;
import java.util.UUID;

/**
 * Счёт клиента. Баланс здесь НЕ хранится — он выводится из журнала
 * {@link LedgerEntry}, чтобы не возникало расхождений «баланс vs проводки».
 */
@Entity
@Table(name = "account")
public class Account {

    @Id
    @UuidGenerator
    @Column(columnDefinition = "uuid")
    private UUID id;

    /** Код валюты по ISO 4217, сумма хранится в минорных единицах этой валюты. */
    @Column(nullable = false, length = 3)
    private String currency;

    @Column(nullable = false)
    private String title;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected Account() {
    }

    public Account(String currency, String title, Instant createdAt) {
        this.currency = currency;
        this.title = title;
        this.createdAt = createdAt;
    }

    public UUID getId() {
        return id;
    }

    public String getCurrency() {
        return currency;
    }

    public String getTitle() {
        return title;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
