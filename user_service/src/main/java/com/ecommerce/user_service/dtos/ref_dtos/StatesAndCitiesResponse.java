package com.ecommerce.user_service.dtos.ref_dtos;

import lombok.Data;

import java.util.List;

/**
 * Response combining states for a country and cities for a chosen default state.
 */
@Data
public class StatesAndCitiesResponse {
    private List<RefStateDto> states;
    private Long defaultStateId;
    private List<RefCityWithPinDto> cities;
}

