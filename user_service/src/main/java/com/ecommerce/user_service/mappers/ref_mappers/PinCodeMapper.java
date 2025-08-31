package com.ecommerce.user_service.mappers.ref_mappers;

import com.ecommerce.user_service.dtos.ref_dtos.PinCodeDto;
import com.ecommerce.user_service.models.ref_model.City;
import com.ecommerce.user_service.models.ref_model.PinCode;

public final class PinCodeMapper {

    private PinCodeMapper() {
        // utility class
    }

    public static PinCodeDto toDto(PinCode pinCode) {
        if (pinCode == null) return null;
        PinCodeDto pinCodeDto = new PinCodeDto();
        pinCodeDto.setId(pinCode.getId());
        pinCodeDto.setCode(pinCode.getCode());
        pinCodeDto.setArea(pinCode.getArea());
        if (pinCode.getCity() != null) {
            pinCodeDto.setCityId(pinCode.getCity().getId());
            // If you need nested CityDto in response, map it here:
            // pinCodeDto.setCity(CityMapper.toDto(pinCode.getCity()));
        }
        return pinCodeDto;
    }

    public static PinCode toEntity(PinCodeDto pinCodeDto) {
        if (pinCodeDto == null) return null;
        PinCode pinCode = new PinCode();
        pinCode.setId(pinCodeDto.getId());
        pinCode.setCode(pinCodeDto.getCode());
        pinCode.setArea(pinCodeDto.getArea());
        if (pinCodeDto.getCityId() != null) {
            City city = new City();
            city.setId(pinCodeDto.getCityId());
            pinCode.setCity(city);
        }
        // If pinCodeDto.getCity() is present and you want to accept nested objects:
        // if (pinCodeDto.getCity() != null) pinCode.setCity(CityMapper.toEntity(pinCodeDto.getCity()));
        return pinCode;
    }
}

