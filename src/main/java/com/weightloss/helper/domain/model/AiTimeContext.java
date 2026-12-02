package com.weightloss.helper.domain.model;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Locale;

/**
 * Immutable snapshot of the phone's system time for one AI operation.
 */
public final class AiTimeContext {

    private static final DateTimeFormatter DATE_TIME_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss", Locale.CHINA);
    private static final DateTimeFormatter TIME_FORMAT =
            DateTimeFormatter.ofPattern("HH:mm", Locale.CHINA);
    private static final DateTimeFormatter WEEKDAY_FORMAT =
            DateTimeFormatter.ofPattern("EEEE", Locale.CHINA);

    private final long epochMillis;
    private final ZoneId zoneId;
    private final ZonedDateTime localDateTime;

    private AiTimeContext(long epochMillis, ZoneId zoneId) {
        this.epochMillis = epochMillis;
        this.zoneId = zoneId;
        this.localDateTime = java.time.Instant.ofEpochMilli(epochMillis)
                .atZone(zoneId);
    }

    public static AiTimeContext now() {
        return at(System.currentTimeMillis(), ZoneId.systemDefault());
    }

    public static AiTimeContext at(long epochMillis, ZoneId zoneId) {
        return new AiTimeContext(epochMillis, zoneId);
    }

    public long getEpochMillis() {
        return epochMillis;
    }

    public ZoneId getZoneId() {
        return zoneId;
    }

    public String getIsoDate() {
        return localDateTime.toLocalDate().format(DateTimeFormatter.ISO_DATE);
    }

    public String getClockTime() {
        return localDateTime.toLocalTime().format(TIME_FORMAT);
    }

    public String getDateTime() {
        return localDateTime.format(DATE_TIME_FORMAT);
    }

    public String getWeekday() {
        return localDateTime.format(WEEKDAY_FORMAT);
    }

    public String getTimePeriod() {
        int hour = localDateTime.getHour();
        if (hour >= 5 && hour < 10) {
            return "早上";
        }
        if (hour >= 10 && hour < 14) {
            return "中午";
        }
        if (hour >= 14 && hour < 17) {
            return "下午";
        }
        if (hour >= 17 && hour < 22) {
            return "晚上";
        }
        if (hour >= 22 || hour < 2) {
            return "深夜";
        }
        return "凌晨";
    }

    public long resolveRecordDate(String rawDate) throws DateTimeParseException {
        LocalDate date = LocalDate.parse(rawDate);
        LocalTime time = localDateTime.toLocalTime();
        return date.atTime(time)
                .atZone(zoneId)
                .toInstant()
                .toEpochMilli();
    }
}
