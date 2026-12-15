package ru.arktopru.kopeyka;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

public class HeartbeatTest {

//    @Test
    void bigDeciamlTest() {
        BigDecimal firstOp = new BigDecimal("10.10");
        BigDecimal secondOp = new BigDecimal("10.20");
        BigDecimal result = firstOp.add(secondOp);
        System.out.println("Bigdecimal add: " + result);
        Assertions.assertEquals(0, result.compareTo(new BigDecimal("20.30")));
    }
}
