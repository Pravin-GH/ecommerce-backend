package com.ecommerce.user_service.dtos;

import com.ecommerce.user_service.mappers.AddressMapper;
import com.ecommerce.user_service.models.UserAddress;
import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@JsonInclude(JsonInclude.Include.NON_NULL)
public class AddressDto {
    // Keep static helpers for compatibility, but delegate to the mapper.
    public static AddressDto fromEntity(UserAddress addr) {
        return AddressMapper.toDto(addr);
    }

    public static UserAddress toEntity(AddressDto dto) {
        return AddressMapper.toEntity(dto);
    }

    private Long id;

    @NotBlank
    @Size(max = 100, message = "name max length is 100")
    private String name;

    @NotBlank
    @Size(max = 20, message = "phone max length is 20")
    @Pattern(regexp = "^[0-9+\\-()\\s]{7,20}$",
             message = "phone must contain 7-20 digits and may include + - ( ) spaces")
    private String phone;

    @NotBlank(message = "line1 is required")
    @Size(max = 255, message = "line1 max length is 255")
    private String line1;

    @Size(max = 255, message = "line2 max length is 255")
    private String line2;

    @Size(max = 255, message = "landmark max length is 255")
    private String landmark;

    // Use enum name as String; keep lenient validation. Adjust regex if you want to enforce specific enum values.
    @NotBlank(message = "addressType is required")
    @Size(max = 32, message = "addressType max length is 32")
    private String addressType;

    // Relation IDs (required)
    @NotNull(message = "countryId is required")
    private Long countryId;

    @NotNull(message = "stateId is required")
    private Long stateId;

    @NotNull(message = "cityId is required")
    private Long cityId;

    @NotNull(message = "pinCodeId is required")
    private Long pinCodeId;

    // Display-only fields (optional, for read responses)
    @Size(max = 120, message = "country display name max length is 120")
    private String country;

    @Size(max = 120, message = "state display name max length is 120")
    private String state;

    @Size(max = 120, message = "city display name max length is 120")
    private String city;

    @Size(max = 20, message = "pinCode display max length is 20")
    private String pinCode;
}
