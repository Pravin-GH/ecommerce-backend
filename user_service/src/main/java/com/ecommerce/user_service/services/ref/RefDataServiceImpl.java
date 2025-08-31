package com.ecommerce.user_service.services.ref;

import com.ecommerce.user_service.dtos.ref_dtos.RefCityWithPinDto;
import com.ecommerce.user_service.dtos.ref_dtos.RefCountryDto;
import com.ecommerce.user_service.dtos.ref_dtos.RefLocationByPinDto;
import com.ecommerce.user_service.dtos.ref_dtos.RefStateDto;
import com.ecommerce.user_service.dtos.ref_dtos.StatesAndCitiesResponse;
import com.ecommerce.user_service.models.ref_model.City;
import com.ecommerce.user_service.models.ref_model.Country;
import com.ecommerce.user_service.models.ref_model.PinCode;
import com.ecommerce.user_service.models.ref_model.State;
import com.ecommerce.user_service.repositories.ref.CityRepository;
import com.ecommerce.user_service.repositories.ref.CountryRepository;
import com.ecommerce.user_service.repositories.ref.PinCodeRepository;
import com.ecommerce.user_service.repositories.ref.StateRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class RefDataServiceImpl implements RefDataService {

    private final CountryRepository countryRepository;
    private final StateRepository stateRepository;
    private final CityRepository cityRepository;
    private final PinCodeRepository pinCodeRepository;

    public RefDataServiceImpl(CountryRepository countryRepository,
                              StateRepository stateRepository,
                              CityRepository cityRepository,
                              PinCodeRepository pinCodeRepository) {
        this.countryRepository = countryRepository;
        this.stateRepository = stateRepository;
        this.cityRepository = cityRepository;
        this.pinCodeRepository = pinCodeRepository;
    }

    @Override
    public List<RefCountryDto> getCountries() {
        // Property is 'countryName', not 'name'
        List<Country> countries = countryRepository.findAllByOrderByCountryNameAsc();
        return countries.stream()
                .map(c -> new RefCountryDto(c.getId(), c.getCountryName(), c.getCountryCode()))
                .collect(Collectors.toList());
    }

    @Override
    public StatesAndCitiesResponse getStatesAndDefaultCities(Long countryId, String defaultStateCode) {
        // Property is 'stateName', not 'name'
        List<State> states = stateRepository.findByCountryIdOrderByStateNameAsc(countryId);
        List<RefStateDto> stateDtos = states.stream()
                .map(s -> new RefStateDto(s.getId(), s.getStateName(), s.getStateCode()))
                .collect(Collectors.toList());

        Long defaultStateId = pickDefaultStateId(states, defaultStateCode);
        List<RefCityWithPinDto> cities = (defaultStateId == null) ? List.of() : getCitiesByStateId(defaultStateId);

        StatesAndCitiesResponse resp = new StatesAndCitiesResponse();
        resp.setStates(stateDtos);
        resp.setDefaultStateId(defaultStateId);
        resp.setCities(cities);
        return resp;
    }

    @Override
    public List<RefCityWithPinDto> getCitiesByStateId(Long stateId) {
        // Property is 'cityName', not 'name'
        return cityRepository.findByStateIdOrderByCityNameAsc(stateId).stream()
                .map(this::toCityWithPin)
                .collect(Collectors.toList());
    }

    @Override
    public RefLocationByPinDto getLocationByPinCode(String pinCode) {
        if (pinCode == null || pinCode.isBlank()) {
            return null;
        }
        PinCode pin = pinCodeRepository.findByCodeIgnoreCase(pinCode.trim()).orElse(null);
        if (pin == null) {
            return null;
        }
        City city = pin.getCity();
        State state = (city != null) ? city.getState() : null;
        Country country = (state != null) ? state.getCountry() : null;

        RefLocationByPinDto dto = new RefLocationByPinDto();
        dto.setPinId(pin.getId());
        dto.setPinCode(pin.getCode());
        if (city != null) {
            dto.setCityId(city.getId());
            dto.setCityName(city.getCityName());
        }
        if (state != null) {
            dto.setStateId(state.getId());
            dto.setStateName(state.getStateName());
            dto.setStateCode(state.getStateCode());
        }
        if (country != null) {
            dto.setCountryId(country.getId());
            dto.setCountryName(country.getCountryName());
            dto.setCountryCode(country.getCountryCode());
        }
        return dto;
    }

    private Long pickDefaultStateId(List<State> states, String defaultStateCode) {
        if (states == null || states.isEmpty()) return null;
        if (defaultStateCode != null && !defaultStateCode.isBlank()) {
            return states.stream()
                    .filter(s -> defaultStateCode.equalsIgnoreCase(String.valueOf(s.getStateCode())))
                    .map(State::getId)
                    .findFirst()
                    .orElseGet(() -> states.stream()
                            .min(Comparator.comparing(State::getStateName))
                            .map(State::getId)
                            .orElse(null));
        }
        return states.stream()
                .min(Comparator.comparing(State::getStateName))
                .map(State::getId)
                .orElse(null);
    }

    private RefCityWithPinDto toCityWithPin(City city) {
        Long pinId = null;
        String pinCode = null;
        // Pick the first available pin code as default if present
        if (city.getPinCodes() != null && !city.getPinCodes().isEmpty()) {
            PinCode pin = city.getPinCodes().get(0);
            if (pin != null) {
                pinId = pin.getId();
                pinCode = pin.getCode();
            }
        }
        return new RefCityWithPinDto(city.getId(), city.getCityName(), pinId, pinCode);
    }
}
