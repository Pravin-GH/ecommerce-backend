package com.ecommerce.user_service.mappers.ref_mappers;

import com.ecommerce.user_service.dtos.ref_dtos.CityDto;
import com.ecommerce.user_service.dtos.ref_dtos.StateDto;
import com.ecommerce.user_service.models.ref_model.City;
import com.ecommerce.user_service.models.ref_model.Country;
import com.ecommerce.user_service.models.ref_model.State;

public final class CityMapper {
    private CityMapper() {}

    public static CityDto toDto(City city) {
        if (city == null) return null;
        State state = city.getState();
        StateDto stateDto = null;
        Long stateId = null;

/*
        if (state != null) {
            stateId = state.getId();
            Country country = state.getCountry();
            CountryDto countryDto = null;
            Long countryId = null;

            if (country != null) {
                countryId = country.getId();
                // Minimal expansion to avoid heavy fetches; add more fields if needed
                countryDto = CountryDto.builder()
                        .id(country.getId())
                        .countryCode(country.getCountryCode())
                        .countryName(country.getCountryName())
                        .currency(country.getCurrency())
                        .currencySymbol(country.getCurrencySymbol())
                        .build();
            }

            stateDto = StateDto.builder()
                    .id(state.getId())
                    .name(state.getName())
                    .stateCode(state.getStateCode())
                    .isoCode(state.getIsoCode())
                    .countryId(countryId)
                    .country(countryDto)
                    .build();
        }
*/

        return CityDto.builder()
                .id(city.getId())
                .name(city.getCityName())
                .stateId(city.getState().getId())
//                .state(stateDto)
                .build();
    }

    public static City toEntity(CityDto cityDto) {
        if (cityDto == null) return null;

        City city = new City();
        city.setId(cityDto.getId());
        city.setCityName(cityDto.getName());

/*
        if (cityDto.getState() != null && cityDto.getState().getId() != null) {
            State s = new State();
            s.setId(cityDto.getState().getId());
            // Optionally set country on state if provided
            if (cityDto.getState().getCountry() != null && cityDto.getState().getCountry().getId() != null) {
                Country c = new Country();
                c.setId(cityDto.getState().getCountry().getId());
//                c.setCountryCode(cityDto.getState().getCountry().getCountryCode());
//                c.setCountryName(cityDto.getState().getCountry().getCountryName());
//                c.setCurrency(cityDto.getState().getCountry().getCurrency());
//                c.setCurrencySymbol(cityDto.getState().getCountry().getCurrencySymbol());
//                c.setCountryLanguage(cityDto.getState().getCountry().getCountryLanguage());
                s.setCountry(c);
            } else if (cityDto.getState().getCountryId() != null) {
                Country c = new Country();
                c.setId(cityDto.getState().getCountryId());
                s.setCountry(c);
            }
            city.setState(s);
        } else if (cityDto.getStateId() != null) {
*/
            State s = new State();
            s.setId(cityDto.getStateId());
            city.setState(s);
//        }

        return city;
    }
}
