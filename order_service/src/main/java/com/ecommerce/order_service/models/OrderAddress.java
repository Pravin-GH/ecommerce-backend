package com.ecommerce.order_service.models;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.time.LocalDateTime;

//@Embeddable
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity(name = "order_addresses")
@Table(name = "order_addresses")
public class OrderAddress extends BaseModel {

        @Column
    private LocalDateTime lastUsedAt;

    @Column(nullable = false, length = 100)
        @NotBlank(message = "Name is required")
        @Size(max = 100, message = "Name must be less than 100 characters")
    private String name;

        @Column(nullable = false, length = 20)
        @NotBlank(message = "Phone number is required")
        @Pattern(regexp = "^[+]*[(]?[0-9]{1,4}[)]?[-\\s./0-9]*$", message = "Invalid phone number format")
    private String phone;

        @Column(nullable = false, length = 255)
        @NotBlank(message = "Address line 1 is required")
        @Size(max = 255, message = "Address line 1 must be less than 255 characters")
    private String line1;

        @Column(length = 255)
        @Size(max = 255, message = "Address line 2 must be less than 255 characters")
    private String line2;

        @Column(nullable = false, length = 100)
        @NotBlank(message = "City is required")
        @Size(max = 100, message = "City must be less than 100 characters")
    private String city;
        @Column(nullable = false)
        @NotNull(message = "State ID is required")
    private Long cityId;

        @Column(nullable = false, length = 100)
        @NotBlank(message = "State is required")
        @Size(max = 100, message = "State must be less than 100 characters")
    private String state;
        @Column(nullable = false)
        @NotNull(message = "State Code is required")
    private Long stateCode;
        @Column(nullable = false)
        @NotNull(message = "State Id is required")
    private Long stateId;

        @Column(nullable = false, length = 20)
        @NotBlank(message = "ZIP/Postal code is required")
        @Size(max = 20, message = "ZIP/Postal code must be less than 20 characters")
    private String zip;
        @Column(nullable = false)
        @NotNull(message = "Pincode Id is required")
    private Long zipId;

        @Column(nullable = false)//, length = 2)
        @NotBlank(message = "Country code is required")
//        @Size(min = 2, max = 2, message = "Country code must be 2 characters (ISO 3166-1 alpha-2)")
    private String country;
        @Column(nullable = false)
        @NotNull(message = "Country Code is required")
    private Long countryCode;
        @Column(nullable = false)
        @NotNull(message = "Country ID is required")
    private Long countryId;

        @Column(length = 255)
        @Size(max = 255, message = "Landmark must be less than 255 characters")
    private String landmark;

        @Column(nullable = false)
    private Long userId;

        @Column(length = 20)
        @Enumerated(EnumType.STRING)
    private AddressType addressType;


    public String toFormattedString() {
        return String.format("""
                %s
                %s
                %s
                %s, %s %s
                %s
                %s""",
                name,
                line1,
                line2 != null && !line2.isBlank() ? line2 : "",
                city, state, zip,
                country,
                phone
        ).replaceAll("(?m)^[ \\t]*\\r?\\n", "");
    }

    public boolean isValid() {
        return name != null && !name.isBlank() &&
               phone != null && !phone.isBlank() &&
               line1 != null && !line1.isBlank() &&
               city != null && !city.isBlank() &&
               state != null && !state.isBlank() &&
               zip != null && !zip.isBlank() &&
               country != null && country.length() == 2;
    }
}
