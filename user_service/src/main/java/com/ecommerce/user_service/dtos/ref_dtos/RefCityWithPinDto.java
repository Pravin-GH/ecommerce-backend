package com.ecommerce.user_service.dtos.ref_dtos;

import java.util.ArrayList;
import java.util.List;

import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Minimal city representation with inline pins (one city -> many pins).
 */
@Data
@NoArgsConstructor
public class RefCityWithPinDto {
    private Long id;
    private String name;
    private List<RefPinDto> pins = new ArrayList<>();

    public RefCityWithPinDto(Long id, String name, List<RefPinDto> pins) {
        this.id = id;
        this.name = name;
        this.pins = (pins != null) ? pins : new ArrayList<>();
    }

    // Convenience for single-pin construction if ever needed
    public static RefCityWithPinDto ofSinglePin(Long id, String name, Long pinId, String pinCode) {
        List<RefPinDto> list = new ArrayList<>();
        if (pinId != null && pinCode != null) list.add(new RefPinDto(pinId, pinCode));
        return new RefCityWithPinDto(id, name, list);
    }

    public void setPins(List<RefPinDto> pins) { this.pins = pins != null ? pins : new ArrayList<>(); }

    public static class RefPinDto {
        private Long id;
        private String code;

        public RefPinDto() {}
        public RefPinDto(Long id, String code) {
            this.id = id;
            this.code = code;
        }
        public Long getId() { return id; }
        public String getCode() { return code; }
        public void setId(Long id) { this.id = id; }
        public void setCode(String code) { this.code = code; }
    }
}
