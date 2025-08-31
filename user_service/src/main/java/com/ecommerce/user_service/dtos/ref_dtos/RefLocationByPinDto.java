package com.ecommerce.user_service.dtos.ref_dtos;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Location details resolved from a pin code.
 * Includes IDs and display names for cascading dropdown preselection.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RefLocationByPinDto {
    private Long countryId;
    private String countryName;
    private String countryCode;

    private Long stateId;
    private String stateName;
    private String stateCode;

    private Long cityId;
    private String cityName;

    private Long pinId;
    private String pinCode;
}

