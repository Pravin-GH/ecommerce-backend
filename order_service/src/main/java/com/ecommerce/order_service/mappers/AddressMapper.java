package com.ecommerce.order_service.mappers;

import com.ecommerce.order_service.dtos.AddressDto;
import com.ecommerce.order_service.models.OrderAddress;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

public final class AddressMapper {

    private AddressMapper() {}

    public static AddressDto toDto(OrderAddress entity) {
        if (entity == null) return null;
        return AddressDto.builder()
                .id(entity.getId())
                .name(entity.getName())
                .phone(entity.getPhone())
                .line1(entity.getLine1())
                .line2(entity.getLine2())
                .city(entity.getCity())
                .state(entity.getState())
                .zip(entity.getZip())
                .country(entity.getCountry())
                .landmark(entity.getLandmark())
                .userId(entity.getUserId())
                .addressType(entity.getAddressType())
                .build();
    }

    public static OrderAddress toEntity(AddressDto dto) {
        if (dto == null) return null;
        OrderAddress entity = new OrderAddress();
        entity.setId(dto.getId());
        entity.setName(dto.getName());
        entity.setPhone(dto.getPhone());
        entity.setLine1(dto.getLine1());
        entity.setLine2(dto.getLine2());
        entity.setCity(dto.getCity());
        entity.setState(dto.getState());
        entity.setZip(dto.getZip());
        entity.setCountry(dto.getCountry());
        entity.setLandmark(dto.getLandmark());
        entity.setUserId(dto.getUserId());
        entity.setAddressType(dto.getAddressType());
        return entity;
    }

    // Optional: in-place update (useful for PATCH/PUT flows)
    public static void updateEntity(AddressDto dto, OrderAddress entity) {
        if (dto == null || entity == null) return;
        entity.setName(dto.getName());
        entity.setPhone(dto.getPhone());
        entity.setLine1(dto.getLine1());
        entity.setLine2(dto.getLine2());
        entity.setCity(dto.getCity());
        entity.setState(dto.getState());
        entity.setZip(dto.getZip());
        entity.setCountry(dto.getCountry());
        entity.setLandmark(dto.getLandmark());
        entity.setAddressType(dto.getAddressType());
    }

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

