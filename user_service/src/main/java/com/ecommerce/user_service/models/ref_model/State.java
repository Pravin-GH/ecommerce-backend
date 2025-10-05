package com.ecommerce.user_service.models.ref_model;

import com.ecommerce.user_service.models.BaseModel;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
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
    name = "states",
    uniqueConstraints = {
        @UniqueConstraint(name = "uk_states_country_name", columnNames = {"country_id", "state_name"}),
        @UniqueConstraint(name = "uk_states_country_code", columnNames = {"country_id", "state_code"})
    },
    indexes = {
        @Index(name = "idx_states_country", columnList = "country_id"),
        @Index(name = "idx_states_name", columnList = "state_name")
    }
)
public class State extends BaseModel {

    @Column(name = "state_name", nullable = false, length = 120)
    @NotBlank
    @Size(max = 120)
    private String stateName;

    @Column(name = "state_code", length = 16)
    @Size(max = 16)
    @Pattern(regexp = "^[A-Za-z0-9\\-_.]{0,16}$",
             message = "State code may contain letters, digits, '-', '_' or '.'")
    private String stateCode; // e.g., "MH"

    @Column(name = "iso_code", length = 16)
    @Size(max = 16)
    private String isoCode; // e.g., "IN-MH"

    // Many states can belong to one country (correct cardinality).
    // Do NOT use OneToOne here, or you'd limit a country to a single state.
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "country_id", nullable = false)
    private Country country;

    @OneToMany(mappedBy = "state", fetch = FetchType.LAZY)
    @JsonIgnore
    private List<City> cities;
}
