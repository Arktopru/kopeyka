package ru.arktopru.kopeyka;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.math.RoundingMode;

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
}
