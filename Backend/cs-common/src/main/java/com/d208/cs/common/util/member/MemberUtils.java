package com.d208.cs.common.util.member;

import com.d208.cs.common.entity.member.Member;

import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.temporal.ChronoUnit;

public class MemberUtils {

    public static final int MAX_LEVEL = 5;
    public static final int QUIZ_EXP = 5;
    public static final int MULTIPLIER = 100;
    public static void setIncreasedExp(Member member, int exp) {
        final int MAX_EXP = member.getLevel() * MULTIPLIER;
        final int curLevel = member.getLevel();
        final int curExp = member.getExp();
        int newExp = 0;

        // MAX_LEVEL일 때는 경험치가 상승하지 않아야한다.
        if (curLevel >= MAX_LEVEL) return;

        newExp = curExp + exp;

        // 레벨 상승조건에 해당하는 경우 레벨 상승 및 경험치 증가처리
        if (MAX_EXP <= curExp + exp) {
            newExp = (curExp + exp) - MAX_EXP;
            member.setLevel(curLevel + 1);
        }

        member.setExp(newExp);

        // MAX_LEVEL에 도달했을 경우 잔여경험치는 0으로 초기화 해준다.
        if (member.getLevel() >= MAX_LEVEL)
            member.setExp(0);
    }

    public static Boolean hasNHoursElapsed(long pastEpochSeconds, int hours) {
        Instant pastTime = Instant.ofEpochSecond(pastEpochSeconds);
        ZoneId koreaZoneId = ZoneId.of("Asia/Seoul");
        ZonedDateTime pastTimeKorea = ZonedDateTime.ofInstant(pastTime, koreaZoneId);
        ZonedDateTime nowKorea = ZonedDateTime.now(koreaZoneId);

        long hoursElapsed = ChronoUnit.HOURS.between(pastTimeKorea, nowKorea);

        return hoursElapsed >= hours;
    }

    public static String getRedisKeyForMember(Member member) {
        return member.getEmail() + " " + member.getProvider();
    }
}
