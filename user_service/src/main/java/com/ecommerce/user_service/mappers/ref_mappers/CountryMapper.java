package com.ecommerce.user_service.mappers.ref_mappers;

import com.ecommerce.user_service.dtos.ref_dtos.CountryDto;
import com.ecommerce.user_service.models.ref_model.Country;
import com.ecommerce.user_service.models.ref_model.TimeZone;

public final class CountryMapper {
    private CountryMapper() {}

    public static CountryDto toDto(Country country) {
        if (country == null) return null;
        return CountryDto.builder()
                .id(country.getId())
                .countryCode(country.getCountryCode())
                .countryName(country.getCountryName())
                .countryLanguage(country.getCountryLanguage())
                .currency(country.getCurrency())
                .currencySymbol(country.getCurrencySymbol())
                .continent(country.getContinent())
                .iso2(country.getIso2())
                .iso3(country.getIso3())
                .numericCode(country.getNumericCode())
                .phoneCode(country.getPhoneCode())
                .timeZoneId(country.getTimeZoneRef() != null ? country.getTimeZoneRef().getId() : null)
                .build();
    }

    public static Country toEntity(CountryDto countryDto) {
        if (countryDto == null) return null;
        Country country = new Country();
        country.setId(countryDto.getId());
        country.setCountryCode(countryDto.getCountryCode());
        country.setCountryName(countryDto.getCountryName());
        country.setCountryLanguage(countryDto.getCountryLanguage());

// For Future Use Cases: setCurrency keeps symbol in sync if implemented; else set both
//        if (countryDto.getCurrency() != null) {
//            try {
//                country.setCurrency(countryDto.getCurrency());
//            } catch (IllegalArgumentException ex) {
//                // fallback if validation enforced at entity setter; otherwise set raw
//                country.setCurrency(countryDto.getCurrency());
//                country.setCurrencySymbol(countryDto.getCurrencySymbol());
//            }
//        } else {
//            country.setCurrency(null);
            country.setCurrencySymbol(countryDto.getCurrencySymbol());
//        }
        country.setContinent(countryDto.getContinent());
        country.setIso2(countryDto.getIso2());
        country.setIso3(countryDto.getIso3());
        country.setNumericCode(countryDto.getNumericCode());
        country.setPhoneCode(countryDto.getPhoneCode());
        if (countryDto.getTimeZoneId() != null) {
            TimeZone tz = new TimeZone();
            tz.setId(countryDto.getTimeZoneId());
            country.setTimeZoneRef(tz);
        }
        return country;
    }
}

