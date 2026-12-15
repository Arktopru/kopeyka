package ru.arktopru.kopeyka;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import ru.arktopru.kopeyka.web.dto.AccountResponse;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.temporal.Temporal;
import java.time.temporal.TemporalAccessor;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class HeartbeatTest {

    @Test
    void bigDecimalTest() {
        BigDecimal firstOp = new BigDecimal("10.10");
        BigDecimal secondOp = new BigDecimal("10.20");
        BigDecimal result = firstOp.add(secondOp);
        System.out.println("BigDecimal add result: " + result);
        Assertions.assertEquals(0, result.compareTo(new BigDecimal("20.30")));
    }

    @Test
    void bigDecimalTestCorrection() {
        BigDecimal firstOp = new BigDecimal("10.10");
        BigDecimal secondOp = new BigDecimal("10.20");
        BigDecimal result = firstOp.add(secondOp);
        System.out.println("BigDecimal add result: " + result.setScale(2, RoundingMode.HALF_EVEN));
        Assertions.assertNotEquals(new BigDecimal("20.3"), result);
        Assertions.assertEquals(0, result.compareTo(new BigDecimal("20.3")));
    }

    @Test
    void testAccountResponse() {
        UUID responseUUID = UUID.randomUUID();
        String title = "Тест ответа";
        String currency = "rub";
        Instant responseDate = Instant.ofEpochMilli(1);
        Pattern pattern = Pattern.compile("^[A-Za-z]{3}$");

        AccountResponse accountResponse = new AccountResponse(
            responseUUID,
            currency,
            title,
            responseDate
        );
        Matcher matcher = pattern.matcher(accountResponse.currency());
        Assertions.assertTrue(matcher.matches());
    }
}
