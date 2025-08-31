package com.ecommerce.user_service.dtos;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class SignUpUserDto {

    /**
     * For a create (signup) request, id must not be provided by clients.
     */
    @Size(max = 32, message = "title max length is 32")
    private String title;

    @NotBlank(message = "firstName is required")
    @Size(max = 100, message = "firstName max length is 100")
    private String firstName;

    @Size(max = 100, message = "lastName max length is 100")
    private String lastName;

    /**
     * Normalized to 'phone' for Java conventions.
     * Accept both 'phone' and legacy 'Phone' from clients.
     */
    @JsonAlias({"Phone"})
    @Size(max = 20, message = "phone max length is 20")
    @Pattern(regexp = "^[0-9+\\-()\\s]{7,20}$",
             message = "phone must contain 7-20 digits and may include + - ( ) spaces")
    private String phone;

    @NotBlank(message = "email is required")
    @Email(message = "email must be a valid email address")
    @Size(max = 255, message = "email max length is 255")
    private String email;

    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    @NotBlank(message = "password is required")
    @Size(min = 8, max = 128, message = "password must be 8-128 characters long")
    private String password;

//    private String roleName;

    // private String roleName = "CUSTOMER"; // consider handling roles server-side

    @Size(max = 100, message = "profession max length is 100")
    private String profession;

    /**
     * Address for signup. Validates nested fields.
     * Mapped to User/UserAddress in a mapper (e.g., UserMapper.fromSignUpDto).
     */
    @Valid
    private AddressDto address;
}
