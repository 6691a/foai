package kr.foai.util;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;

import static java.util.Objects.requireNonNull;


@Component
public class DateTimeUtil {

    @Value("${spring.application.timezone}")
    private String timezone;


    private ZoneId getZoneId() {
        return ZoneId.of(timezone);
    }

    public OffsetDateTime convertDateTime(OffsetDateTime dateTime) {
        requireNonNull(dateTime);
        ZoneId zone = getZoneId();
        return dateTime.atZoneSameInstant(zone).toOffsetDateTime();
    }


    public OffsetDateTime now() {
        return OffsetDateTime.now(ZoneOffset.UTC);
    }
}
