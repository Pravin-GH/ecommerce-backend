package com.ecommerce.user_service.controller;

import com.ecommerce.user_service.dtos.ref_dtos.RefCityWithPinDto;
import com.ecommerce.user_service.dtos.ref_dtos.RefCountryDto;
import com.ecommerce.user_service.dtos.ref_dtos.RefLocationByPinDto;
import com.ecommerce.user_service.dtos.ref_dtos.StatesAndCitiesResponse;
import com.ecommerce.user_service.services.ref.RefDataService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping({"/ref", "/ref/"})
public class RefDataController {

    private final RefDataService refDataService;

    public RefDataController(RefDataService refDataService) {
        this.refDataService = refDataService;
    }

    @GetMapping("/countries")
    public ResponseEntity<List<RefCountryDto>> getCountries() {
        return ResponseEntity.ok(refDataService.getCountries());
    }

    @GetMapping("/countries/{countryId}/states")
    public ResponseEntity<StatesAndCitiesResponse> getStatesAndDefaultCities(
            @PathVariable Long countryId,
            @RequestParam(name = "defaultStateCode", defaultValue = "MH") String defaultStateCode
    ) {
        return ResponseEntity.ok(refDataService.getStatesAndDefaultCities(countryId, defaultStateCode));
    }

    @GetMapping("/states/{stateId}/cities")
    public ResponseEntity<List<RefCityWithPinDto>> getCitiesByState(@PathVariable Long stateId) {
        return ResponseEntity.ok(refDataService.getCitiesByStateId(stateId));
    }

    @GetMapping("/pins/{pinCode}")
    public ResponseEntity<RefLocationByPinDto> getLocationByPin(@PathVariable String pinCode) {
        RefLocationByPinDto dto = refDataService.getLocationByPinCode(pinCode);
        return ResponseEntity.ok(dto);
    }
}
