package ru.arktopru.kopeyka.web.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateEntryRequest(
        /** Сумма в минорных единицах валюты счёта; ноль запрещён сервисом и БД. */
        @NotNull(message = "сумма обязательна")
        Long amount,

        @NotBlank(message = "txn_id обязателен")
        @Size(max = 200)
        String txnId,

        @NotBlank(message = "описание обязательно")
        @Size(max = 500)
        String description
) {
}
