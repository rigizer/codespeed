package com.d208.cs.common.util;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

public class TimeConvertTest {
    @Test
    public void test() {
        System.out.println(TimeUtils.toUnixTime(LocalDateTime.now()));
    }
}
