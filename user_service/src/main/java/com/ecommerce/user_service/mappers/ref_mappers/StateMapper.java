package com.ecommerce.user_service.mappers.ref_mappers;

import com.ecommerce.user_service.dtos.ref_dtos.StateDto;
import com.ecommerce.user_service.models.ref_model.Country;
import com.ecommerce.user_service.models.ref_model.State;

public final class StateMapper {
    private StateMapper() {}

    public static StateDto toDto(State state) {
        if (state == null) return null;

        Country country = state.getCountry();
        Long countryId = null;

//        CountryDto countryDto = null;
//        if (country != null) {
//            countryId = country.getId();
//            // Minimal expansion; add more fields if needed
//            countryDto = CountryDto.builder()
//                    .id(country.getId())
//                    .countryCode(country.getCountryCode())
//                    .countryName(country.getCountryName())
//                    .currency(country.getCurrency())
//                    .currencySymbol(country.getCurrencySymbol())
//                    .build();
//        }

        return StateDto.builder()
                .id(state.getId())
                .name(state.getStateName())
                .stateCode(state.getStateCode())
                .isoCode(state.getIsoCode())
                .countryId(state.getCountry().getId())
//                .country(countryDto)
                .build();
    }

    public static State toEntity(StateDto stateDto) {
        if (stateDto == null) return null;
        State e = new State();
        e.setId(stateDto.getId());
        e.setStateName(stateDto.getName());
        e.setStateCode(stateDto.getStateCode());
        e.setIsoCode(stateDto.getIsoCode());

        // Prefer expanded country if present, else fallback to ID
//        if (stateDto.getCountry() != null && stateDto.getCountry().getId() != null) {
//            Country c = new Country();
//            c.setId(stateDto.getCountry().getId());
//            e.setCountry(c);
//        } else if (stateDto.getCountryId() != null) {
            Country c = new Country();
            c.setId(stateDto.getCountryId());
            e.setCountry(c);
//        }

        return e;
    }
}
