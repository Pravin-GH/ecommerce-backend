package com.ecommerce.user_service.models.ref_model;

import com.ecommerce.user_service.models.BaseModel;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(
    name = "cities",
    uniqueConstraints = {
        @UniqueConstraint(name = "uk_cities_state_name", columnNames = {"state_id", "city_name"})
    },
    indexes = {
        @Index(name = "idx_cities_state", columnList = "state_id"),
        @Index(name = "idx_cities_name", columnList = "city_name")
    }
)
public class City extends BaseModel {

    @Column(name = "city_name", nullable = false, length = 150)
    @NotBlank
    @Size(max = 150)
    private String cityName;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "state_id", nullable = false)
    private State state;

    // Changed: a city can have many pin codes
    @OneToMany(mappedBy = "city", fetch = FetchType.LAZY)
    @JsonIgnore
    private List<PinCode> pinCodes;
}
