package com.ecommerce.user_service.mappers.ref_mappers;

import com.ecommerce.user_service.dtos.ref_dtos.TimeZoneDto;
import com.ecommerce.user_service.models.ref_model.TimeZone;

public final class TimeZoneMapper {

    private TimeZoneMapper() {
        // utility class
    }

    public static TimeZoneDto toDto(TimeZone timeZone) {
        if (timeZone == null) return null;
        TimeZoneDto timeZoneDto = new TimeZoneDto();
        timeZoneDto.setId(timeZone.getId());
        timeZoneDto.setZoneId(timeZone.getZoneId());
        timeZoneDto.setUtcOffset(timeZone.getUtcOffset());
        timeZoneDto.setOffsetMinutes(timeZone.getOffsetMinutes());
        timeZoneDto.setDisplayName(timeZone.getDisplayName());
        return timeZoneDto;
    }

    public static TimeZone toEntity(TimeZoneDto timeZoneDto) {
        if (timeZoneDto == null) return null;
        TimeZone timeZone = new TimeZone();
        timeZone.setId(timeZoneDto.getId());
        timeZone.setZoneId(timeZoneDto.getZoneId());
        timeZone.setUtcOffset(timeZoneDto.getUtcOffset());
        timeZone.setOffsetMinutes(timeZoneDto.getOffsetMinutes());
        timeZone.setDisplayName(timeZoneDto.getDisplayName());
        return timeZone;
    }
}

