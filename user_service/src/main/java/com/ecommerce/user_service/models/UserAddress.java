package com.ecommerce.user_service.models;

import com.ecommerce.user_service.models.ref_model.AddressType;
import com.ecommerce.user_service.models.ref_model.City;
import com.ecommerce.user_service.models.ref_model.Country;
import com.ecommerce.user_service.models.ref_model.PinCode;
import com.ecommerce.user_service.models.ref_model.State;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "user_addresses")
public class UserAddress extends BaseModel {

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

    // Replaced String city with relation
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "city_id", nullable = false)
    @NotNull(message = "City is required")
    private City city;

    // Replaced String state with relation
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "state_id", nullable = false)
    @NotNull(message = "State is required")
    private State state;

    // Replaced String zip with relation to PinCode
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "pin_code_id", nullable = false)
    @NotNull(message = "PIN code is required")
    private PinCode pinCode;

    // Replaced String country with relation
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "country_id", nullable = false)
    @NotNull(message = "Country is required")
    private Country country;

    @Column(length = 255)
    @Size(max = 255, message = "Landmark must be less than 255 characters")
    private String landmark;

    @Column(length = 20, nullable = false)
    @Enumerated(EnumType.STRING)
    @NotNull(message = "Address type is required")
    private AddressType addressType;

    // New: owning side of 1:1 relation to User; FK user_id is in user_addresses
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    @JsonIgnore
    private User user;

    public void setUser(User user) {
        this.user = user;
        if (user != null && user.getAddress() != this) {
            user.setAddress(this);
        }
    }

    public String toFormattedString() {
        final String line2Str = (line2 != null && !line2.isBlank()) ? line2 : "";
        final String cityStr = city != null ? safeName(city) : "";
        final String stateStr = state != null ? safeName(state) : "";
        final String pinStr = pinCode != null ? safeCode(pinCode) : "";
        final String countryStr = country != null ? safeName(country) : "";

        return String.format("""
                %s
                %s
                %s
                %s, %s %s
                %s
                %s""",
                name,
                line1,
                line2Str,
                cityStr, stateStr, pinStr,
                countryStr,
                phone
        ).replaceAll("(?m)^[ \\t]*\\r?\\n", "");
    }

    private String safeName(Object o) {
        // Try common 'name' accessor methods without tight coupling
        try {
            return (String) o.getClass().getMethod("getName").invoke(o);
        } catch (Exception ignore) {
        }
        // Fallback to id if available
        try {
            Object id = o.getClass().getMethod("getId").invoke(o);
            return id != null ? String.valueOf(id) : "";
        } catch (Exception ignore) {
        }
        return "";
    }

    private String safeCode(PinCode pc) {
        try {
            String code = pc.getCode();
            return code != null ? code : "";
        } catch (Exception ignore) {
            return "";
        }
    }

    public boolean isValid() {
        return name != null && !name.isBlank() &&
               phone != null && !phone.isBlank() &&
               line1 != null && !line1.isBlank() &&
               city != null &&
               state != null &&
               pinCode != null &&
               country != null;
    }

    // Ensure link and defaults even if setters were bypassed by a mapper/builder
    @PrePersist
    @PreUpdate
    private void syncUserLinkAndDefaults() {
        if (this.user != null && this.user.getAddress() != this) this.user.setAddress(this);
        if (this.addressType == null) this.addressType = AddressType.BOTH;
        // Validate mandatory relations to avoid silent misses
        if (this.city == null || this.state == null || this.country == null || this.pinCode == null) {
            throw new IllegalStateException("UserAddress is missing required relations (city/state/country/pinCode)");
        }
    }
}
