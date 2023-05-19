package com.d208.cs.common.util;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.temporal.ChronoUnit;

public class TimeConvertTest {
    @Test
    public void test() {
        System.out.println(TimeUtils.toUnixTime(LocalDateTime.now()));
    }

    @Test
    public void timeElapsedTest() {
        // 30분전으로 설정 후 그 시간으로 부터 1시간이 지났는지 체크
        Assertions.assertEquals(hasNHoursElapsed(TimeUtils.toUnixTime(LocalDateTime.now()) - 1800, 1), false);
        // 2시간전으로 설정 후 그 시간으로부터 1시간이 지났는지 체크
        Assertions.assertEquals(hasNHoursElapsed(TimeUtils.toUnixTime(LocalDateTime.now()) - 7200, 1), true);
    }
    public static Boolean hasNHoursElapsed(long pastEpochSeconds, int hours) {
        Instant pastTime = Instant.ofEpochSecond(pastEpochSeconds);
        ZoneId koreaZoneId = ZoneId.of("Asia/Seoul");
        ZonedDateTime pastTimeKorea = ZonedDateTime.ofInstant(pastTime, koreaZoneId);
        ZonedDateTime nowKorea = ZonedDateTime.now(koreaZoneId);

        long hoursElapsed = ChronoUnit.HOURS.between(pastTimeKorea, nowKorea);

        return hoursElapsed >= hours;
    }
}
