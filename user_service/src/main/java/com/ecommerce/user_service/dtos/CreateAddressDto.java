package com.ecommerce.user_service.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

/**
 * Create-only Address DTO.
 * Uses relation IDs (countryId/stateId/cityId/pinCodeId) as per ref_model entities.
 */
@Getter
@Setter
public class CreateAddressDto {
    @NotBlank
    @Size(max = 100)
    private String name;

    @NotBlank
    @Size(max = 20)
    @Pattern(regexp = "^[+]*[(]?[0-9]{1,4}[)]?[-\\s./0-9]*$")
    private String phone;

    @NotBlank
    @Size(max = 255)
    private String line1;

    @Size(max = 255)
    private String line2;

    @Size(max = 255)
    private String landmark;

    // Enum name expected (e.g., "HOME", "OFFICE"). Converted server-side.
    @NotBlank
    private String addressType;

    // Relation IDs aligned with entities
    @NotNull
    private Long countryId;

    @NotNull
    private Long stateId;

    @NotNull
    private Long cityId;

    @NotNull
    private Long pinCodeId;
}
