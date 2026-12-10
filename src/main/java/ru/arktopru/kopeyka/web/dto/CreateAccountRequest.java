package ru.arktopru.kopeyka.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CreateAccountRequest(
        @Pattern(regexp = "^[A-Za-z]{3}$", message = "валюта — три буквы ISO 4217")
        String currency,

        @NotBlank(message = "название счёта обязательно")
        @Size(max = 200)
        String title
) {
}
