package com.ecommerce.user_service.dtos.ref_dtos;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class TimeZoneDto {
    private Long id;
    private String zoneId;         // IANA ID, e.g., "Asia/Kolkata"
    private String displayName;    // Friendly name
    private String utcOffset;      // "+05:30"
    private Integer offsetMinutes; // 330
    private Boolean observesDst;   // Daylight Saving Time
}

