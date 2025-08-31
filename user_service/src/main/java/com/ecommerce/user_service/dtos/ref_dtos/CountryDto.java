package com.ecommerce.user_service.dtos.ref_dtos;

import com.ecommerce.user_service.models.ref_model.Language;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class CountryDto {
    private Long id;
    private String countryCode;
    private String countryName;
    private Language countryLanguage;
    private String currency;       // ISO 4217 code, e.g., "INR"
    private String currencySymbol; // e.g., "₹"
    private String continent;
    private String iso2;
    private String iso3;
    private Integer numericCode;
    private Integer phoneCode;

    // Relation ID (lean payloads / linking)
    private Long timeZoneId;

    // Optional expanded object (avoid extra client call when needed)
//    private TimeZoneDto timeZone;
}
