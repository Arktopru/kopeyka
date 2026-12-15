package ru.arktopru.kopeyka;

import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import ru.arktopru.kopeyka.domain.Account;
import ru.arktopru.kopeyka.web.dto.AccountResponse;

import java.time.Instant;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class AccountResponseTest {

    @Test
    void fromMethodCopiesAllFieldsFromAccount() {
        UUID accountId = UUID.randomUUID();
        String title = "Тест ответа";
        String currency = "rub";
        Instant accountDate = Instant.ofEpochMilli(1);
        Account account = new Account(currency, title, accountDate);
        ReflectionTestUtils.setField(account, "id", accountId);
        AccountResponse accountResponse = AccountResponse.from(account);

        System.out.println("Account id: " + account.getId());

        assertEquals(account.getId(), accountResponse.id(), "AccountResponse break id field");
        assertEquals(account.getTitle(), accountResponse.title(), "AccountResponse break title field");
        assertEquals(account.getCurrency(), accountResponse.currency(), "AccountResponse break currency field");
        assertEquals(account.getCreatedAt(), accountResponse.createdAt(), "AccountResponse break createdAt field");
    }
}
