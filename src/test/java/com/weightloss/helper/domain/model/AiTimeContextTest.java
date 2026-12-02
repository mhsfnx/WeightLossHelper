package com.weightloss.helper.domain.model;

import org.junit.Test;

import java.time.ZoneId;
import java.time.ZonedDateTime;

import static org.junit.Assert.assertEquals;

public final class AiTimeContextTest {

    @Test
    public void resolvesDatesUsingTheCapturedSystemTime() {
        ZonedDateTime fixed = ZonedDateTime.of(
                2026,
                12,
                2,
                15,
                30,
                0,
                0,
                ZoneId.of("Asia/Shanghai"));
        AiTimeContext context = AiTimeContext.at(
                fixed.toInstant().toEpochMilli(),
                fixed.getZone());

        assertEquals("2026-12-02", context.getIsoDate());
        assertEquals("15:30", context.getClockTime());
        assertEquals("星期三", context.getWeekday());
        assertEquals("下午", context.getTimePeriod());
        assertEquals(
                fixed.toInstant().toEpochMilli(),
                context.resolveRecordDate("2026-12-02"));
        assertEquals(
                ZonedDateTime.of(2026, 12, 1, 15, 30, 0, 0, fixed.getZone())
                        .toInstant()
                        .toEpochMilli(),
                context.resolveRecordDate("2026-12-01"));
    }
}
