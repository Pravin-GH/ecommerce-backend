package com.ecommerce.order_service.mappers;

import com.ecommerce.order_service.dtos.AddressDto;
import com.ecommerce.order_service.models.AddressType;
import com.ecommerce.order_service.models.OrderAddress;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

public final class AddressMapper {

    private AddressMapper() {}


    public static AddressDto toDto(OrderAddress orderAddress) {
        if (orderAddress == null) return null;
        AddressDto addressDto = new AddressDto();
        addressDto.setId(orderAddress.getId());
        addressDto.setUserId(orderAddress.getUserId());
        addressDto.setName(orderAddress.getName());
        addressDto.setPhone(orderAddress.getPhone());
        addressDto.setLine1(orderAddress.getLine1());
        addressDto.setLine2(orderAddress.getLine2());
        addressDto.setLandmark(orderAddress.getLandmark());
        addressDto.setAddressType(orderAddress.getAddressType() != null ? orderAddress.getAddressType().name() : null);

        if (orderAddress.getCountry() != null) {
            addressDto.setCountryId(orderAddress.getCountryId());
            addressDto.setCountry(orderAddress.getCountry());
            addressDto.setCountryCode(orderAddress.getCountryCode());
        }
        if (orderAddress.getState() != null) {
            addressDto.setStateId(orderAddress.getStateId());
            addressDto.setState(orderAddress.getState());
            addressDto.setStateCode(orderAddress.getStateCode());
        }
        if (orderAddress.getCity() != null) {
            addressDto.setCityId(orderAddress.getCityId());
            addressDto.setCity(orderAddress.getCity());
        }
        if (orderAddress.getZip() != null) {
            addressDto.setPinCodeId(orderAddress.getZipId());
            addressDto.setPinCode(orderAddress.getZip());
        }
        return addressDto;
    }

    public static OrderAddress toEntity(AddressDto addressDto) {
        if (addressDto == null) return null;

        OrderAddress orderAddress = new OrderAddress();
        // map basic fields
        orderAddress.setId(addressDto.getId());
        orderAddress.setUserId(addressDto.getUserId());
        orderAddress.setName(addressDto.getName());
        orderAddress.setPhone(addressDto.getPhone());
        orderAddress.setLine1(addressDto.getLine1());
        orderAddress.setLine2(addressDto.getLine2());
        orderAddress.setLandmark(addressDto.getLandmark());
        orderAddress.setCountry(addressDto.getCountry());
        orderAddress.setCountryId(addressDto.getCountryId());
        orderAddress.setCountryCode(addressDto.getCountryCode());
        orderAddress.setState(addressDto.getState());
        orderAddress.setStateId(addressDto.getStateId());
        orderAddress.setStateCode(addressDto.getStateCode());
        orderAddress.setCity(addressDto.getCity());
        orderAddress.setCityId(addressDto.getCityId());
        orderAddress.setZip(addressDto.getPinCode());
        orderAddress.setZipId(addressDto.getPinCodeId());

        // addressType: case-insensitive, null-safe
        if (addressDto.getAddressType() != null && !addressDto.getAddressType().isBlank()) {
            try {
                orderAddress.setAddressType(AddressType.valueOf(addressDto.getAddressType().toUpperCase()));
            } catch (IllegalArgumentException ex) {
                // upstream @Valid to catch invalid values
            }
        }
        return orderAddress;
    }

    // Optional: in-place update (useful for PATCH/PUT flows)
/*
    public static void updateEntity(AddressDto dto, OrderAddress entity) {
        if (dto == null || entity == null) return;
        entity.setName(dto.getName());
        entity.setPhone(dto.getPhone());
        entity.setLine1(dto.getLine1());
        entity.setLine2(dto.getLine2());
        entity.setCity(dto.getCity());
        entity.setState(dto.getState());
        entity.setZip(dto.getPinCode());
        entity.setCountry(dto.getCountry());
        entity.setLandmark(dto.getLandmark());
        entity.setAddressType(AddressType.valueOf(dto.getAddressType()));
    }
*/

    // Helpers for collections
    public static List<AddressDto> toDtoList(List<OrderAddress> entities) {
        if (entities == null) return null;
        return entities.stream().filter(Objects::nonNull).map(AddressMapper::toDto).collect(Collectors.toList());
    }

    public static List<OrderAddress> toEntityList(List<AddressDto> dtos) {
        if (dtos == null) return null;
        return dtos.stream().filter(Objects::nonNull).map(AddressMapper::toEntity).collect(Collectors.toList());
    }

}

