package com.ecommerce.user_service.mappers;

import com.ecommerce.user_service.dtos.AddressDto;
import com.ecommerce.user_service.dtos.CreateAddressDto;
import com.ecommerce.user_service.models.UserAddress;
import com.ecommerce.user_service.models.ref_model.AddressType;
import com.ecommerce.user_service.models.ref_model.City;
import com.ecommerce.user_service.models.ref_model.Country;
import com.ecommerce.user_service.models.ref_model.PinCode;
import com.ecommerce.user_service.models.ref_model.State;

public final class AddressMapper {
    private AddressMapper() {}

    public static AddressDto toDto(UserAddress userAddress) {
        if (userAddress == null) return null;
        AddressDto addressDto = new AddressDto();
        addressDto.setId(userAddress.getId());
        addressDto.setName(userAddress.getName());
        addressDto.setPhone(userAddress.getPhone());
        addressDto.setLine1(userAddress.getLine1());
        addressDto.setLine2(userAddress.getLine2());
        addressDto.setLandmark(userAddress.getLandmark());
        addressDto.setAddressType(userAddress.getAddressType() != null ? userAddress.getAddressType().name() : null);

        if (userAddress.getCountry() != null) {
            addressDto.setCountryId(userAddress.getCountry().getId());
            addressDto.setCountry(nameOf(userAddress.getCountry())); // FIX: resolve actual name
        }
        if (userAddress.getState() != null) {
            addressDto.setStateId(userAddress.getState().getId());
            addressDto.setState(nameOf(userAddress.getState())); // FIX
        }
        if (userAddress.getCity() != null) {
            addressDto.setCityId(userAddress.getCity().getId());
            addressDto.setCity(nameOf(userAddress.getCity())); // FIX
        }
        if (userAddress.getPinCode() != null) {
            addressDto.setPinCodeId(userAddress.getPinCode().getId());
            addressDto.setPinCode(userAddress.getPinCode().getCode());
        }
        return addressDto;
    }

    public static UserAddress toEntity(AddressDto addressDto) {
        if (addressDto == null) return null;

        UserAddress userAddress = new UserAddress();
        // map basic fields
        userAddress.setId(addressDto.getId());
        userAddress.setName(addressDto.getName());
        userAddress.setPhone(addressDto.getPhone());
        userAddress.setLine1(addressDto.getLine1());
        userAddress.setLine2(addressDto.getLine2());
        userAddress.setLandmark(addressDto.getLandmark());

        // Relations: set by IDs only; display fields are ignored on write.
        if (addressDto.getCountryId() != null) {
            Country c = new Country(); c.setId(addressDto.getCountryId()); userAddress.setCountry(c);
        }
        if (addressDto.getStateId() != null) {
            State s = new State(); s.setId(addressDto.getStateId()); userAddress.setState(s);
        }
        if (addressDto.getCityId() != null) {
            City c = new City(); c.setId(addressDto.getCityId()); userAddress.setCity(c);
        }
        if (addressDto.getPinCodeId() != null) {
            PinCode p = new PinCode(); p.setId(addressDto.getPinCodeId()); userAddress.setPinCode(p);
        }

        // addressType: case-insensitive, null-safe
        if (addressDto.getAddressType() != null && !addressDto.getAddressType().isBlank()) {
            try {
                userAddress.setAddressType(AddressType.valueOf(addressDto.getAddressType().toUpperCase()));
            } catch (IllegalArgumentException ex) {
                // leave null; upstream @Valid should catch invalid values
            }
        }
        return userAddress;
    }

    // CreateAddressDto -> UserAddress
    public static UserAddress toEntity(CreateAddressDto createAddressDto) {
        if (createAddressDto == null) return null;
        UserAddress userAddress = new UserAddress();
        // DO NOT set id for new entities; leave null so Hibernate inserts it

        userAddress.setName(createAddressDto.getName());
        userAddress.setPhone(createAddressDto.getPhone());
        userAddress.setLine1(createAddressDto.getLine1());
        userAddress.setLine2(createAddressDto.getLine2());
        userAddress.setLandmark(createAddressDto.getLandmark());
        if (createAddressDto.getAddressType() != null && !createAddressDto.getAddressType().isBlank()) {
            try {
                userAddress.setAddressType(AddressType.valueOf(createAddressDto.getAddressType().toUpperCase()));
            } catch (IllegalArgumentException ex) {
                userAddress.setAddressType(AddressType.BOTH);
            }
        } else {
            userAddress.setAddressType(AddressType.BOTH);
        }

        if (createAddressDto.getCountryId() != null) {
            Country c = new Country(); c.setId(createAddressDto.getCountryId()); userAddress.setCountry(c);
        }
        if (createAddressDto.getStateId() != null) {
            State s = new State(); s.setId(createAddressDto.getStateId()); userAddress.setState(s);
        }
        if (createAddressDto.getCityId() != null) {
            City c = new City(); c.setId(createAddressDto.getCityId()); userAddress.setCity(c);
        }
        if (createAddressDto.getPinCodeId() != null) {
            PinCode p = new PinCode(); p.setId(createAddressDto.getPinCodeId()); userAddress.setPinCode(p);
        }
        return userAddress;
    }

    // name resolver for ref models ONLY
    private static String nameOf(Object ref) {
        if (ref == null) return null;
        try {
            if (ref instanceof Country) return ((Country) ref).getCountryName();
            if (ref instanceof State)   return ((State) ref).getStateName();
            if (ref instanceof City)    return ((City) ref).getCityName();
            // graceful fallback if a generic getName() exists
            try { return (String) ref.getClass().getMethod("getName").invoke(ref); }
            catch (NoSuchMethodException ignore) { return null; }
        } catch (Exception e) {
            return null;
        }
    }
}
