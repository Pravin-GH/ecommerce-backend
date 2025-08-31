package com.ecommerce.user_service.models.ref_model;

import com.ecommerce.user_service.models.BaseModel;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
public class TimeZone extends BaseModel {

    @Column(nullable = false, unique = true, length = 64)
    private String zoneId; // IANA ID, e.g., "Asia/Kolkata"

    @Column(length = 128)
    private String displayName; // Friendly name

    @Column(length = 6)
    private String utcOffset; // "+05:30", "-08:00"

    private Integer offsetMinutes; // 330 for +05:30

    private Boolean observesDst; // true if DST observed in region

    // Keep offsetMinutes and utcOffset in sync
    public void setOffsetMinutes(Integer minutes) {
        this.offsetMinutes = minutes;
        this.utcOffset = toOffsetString(minutes);
    }

    public void setUtcOffset(String offset) {
        this.utcOffset = normalizeOffset(offset);
        this.offsetMinutes = fromOffsetString(this.utcOffset);
    }

    public static String toOffsetString(Integer minutes) {
        if (minutes == null) return null;
        int total = Math.abs(minutes);
        int h = total / 60;
        int m = total % 60;
        char sign = minutes >= 0 ? '+' : '-';
        return String.format("%c%02d:%02d", sign, h, m);
    }

    public static Integer fromOffsetString(String s) {
        if (s == null || s.isBlank()) return null;
        String v = normalizeOffset(s);
        int sign = v.charAt(0) == '-' ? -1 : 1;
        String[] parts = v.substring(1).split(":");
        int h = Integer.parseInt(parts[0]);
        int m = parts.length > 1 ? Integer.parseInt(parts[1]) : 0;
        return sign * (h * 60 + m);
    }

    private static String normalizeOffset(String s) {
        String v = s.trim();
        if (!(v.startsWith("+") || v.startsWith("-"))) {
            v = "+" + v;
        }
        // Accept "+0530" or "+05:30"
        if (v.length() == 5 && v.charAt(3) != ':') {
            // e.g., +0530 -> +05:30
            v = v.substring(0, 3) + ":" + v.substring(3);
        }
        return v;
    }

    @Override
    public String toString() {
        return zoneId != null ? zoneId : super.toString();
    }
}
