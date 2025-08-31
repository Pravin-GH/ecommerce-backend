package com.ecommerce.user_service.models.ref_model;

import com.ecommerce.user_service.models.BaseModel;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(
    name = "pin_codes",
    uniqueConstraints = {
        @UniqueConstraint(name = "uk_pincode_code", columnNames = {"code"})
    },
    indexes = {
        @Index(name = "idx_pincode_city", columnList = "city_id"),
        @Index(name = "idx_pincode_code", columnList = "code")
    }
)
public class PinCode extends BaseModel {

    @Column(nullable = false, length = 16)
    @NotBlank
    @Size(min = 3, max = 16)
    @Pattern(regexp = "^[A-Za-z0-9\\-\\s]+$", message = "Pin code may contain letters, digits, spaces, or '-'")
    private String code; // e.g., "400001" (IN), "94105" (US)

    @Column(length = 150)
    @Size(max = 150)
    private String area; // locality/area label (optional)

    // Changed: Many pin codes can belong to one city
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "city_id", nullable = false)
    @JsonIgnore
    private City city;
}
