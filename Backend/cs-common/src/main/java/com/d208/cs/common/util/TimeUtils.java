package com.d208.cs.common.util;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.TimeZone;

public class TimeUtils {
    public static final String TIMEZONE_ASIA_SEOUL = "Asia/Seoul";

    public static LocalDateTime toLocalDateTime(long unixTime) {
        return LocalDateTime.ofInstant(Instant.ofEpochSecond(unixTime),
                TimeZone.getTimeZone(TIMEZONE_ASIA_SEOUL).toZoneId());
    }

    public static Long toUnixTime(LocalDateTime localDateTime) {
        return localDateTime.atZone(ZoneId.of(TIMEZONE_ASIA_SEOUL)).toEpochSecond();
    }
}
