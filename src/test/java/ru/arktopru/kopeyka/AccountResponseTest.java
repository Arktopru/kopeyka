package ru.arktopru.kopeyka;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import ru.arktopru.kopeyka.domain.Account;
import ru.arktopru.kopeyka.web.dto.AccountResponse;

import java.time.Instant;

public class AccountResponseTest {

    @Test
    void testAccountResponse() {
        String title = "Тест ответа";
        String currency = "rub";
        Instant accountDate = Instant.ofEpochMilli(1);
        Account account = new Account(currency, title, accountDate);
        AccountResponse accountResponse = AccountResponse.from(account);

        Assertions.assertEquals(title, accountResponse.title(), "AccountResponse break title");
        Assertions.assertEquals(currency, accountResponse.currency(), "AccountResponse break currency code");
        Assertions.assertEquals(accountDate, accountResponse.createdAt(), "AccountResponse break accountDate");
    }
}
