package com.ecommerce.user_service.dtos;

import com.ecommerce.user_service.mappers.AddressMapper;
import com.ecommerce.user_service.models.UserAddress;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateAddressDto {

    public static UserAddress toEntity(CreateAddressDto dto) {
        return AddressMapper.toEntity(dto);
    }

    @NotBlank
    @Size(max = 100)
    private String name;

    @NotBlank
    @Size(max = 20)
    @Pattern(regexp = "^[+]*[(]?[0-9]{1,4}[)]?[-\\s./0-9]*$",
            message = "phone must contain 7-20 digits and may include + - ( ) spaces")
    private String phone;

    @NotBlank(message = "line1 is required")
    @Size(max = 255, message = "line1 max length is 255")
    private String line1;

    @Size(max = 255, message = "line2 max length is 255")
    private String line2;

    @Size(max = 255, message = "landmark max length is 255")
    private String landmark;

    // Enum name expected (e.g., "HOME", "OFFICE"). Converted server-side.
    @NotBlank(message = "addressType is required")
    @Size(max = 32, message = "addressType max length is 32")
    private String addressType;

    // Relation IDs aligned with entities
    @NotNull(message = "countryId is required")
    private Long countryId;

    @NotNull(message = "stateId is required")
    private Long stateId;

    @NotNull(message = "cityId is required")
    private Long cityId;

    @NotNull(message = "pinCodeId is required")
    private Long pinCodeId;
}
