package com.ecommerce.user_service.services.ref;

import com.ecommerce.user_service.dtos.ref_dtos.RefCityWithPinDto;
import com.ecommerce.user_service.dtos.ref_dtos.RefCountryDto;
import com.ecommerce.user_service.dtos.ref_dtos.RefLocationByPinDto;
import com.ecommerce.user_service.dtos.ref_dtos.StatesAndCitiesResponse;

import java.util.List;

public interface RefDataService {
    List<RefCountryDto> getCountries();
    StatesAndCitiesResponse getStatesAndDefaultCities(Long countryId, String defaultStateCode);
    List<RefCityWithPinDto> getCitiesByStateId(Long stateId);
    RefLocationByPinDto getLocationByPinCode(String pinCode);
}
