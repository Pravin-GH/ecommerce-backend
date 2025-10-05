package com.ecommerce.user_service.models.ref_model;

import com.ecommerce.user_service.models.BaseModel;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Setter
@Getter
@Entity
@Table(
    name = "countries",
    uniqueConstraints = {
        @UniqueConstraint(name = "uk_countries_code", columnNames = {"country_code"}),
        @UniqueConstraint(name = "uk_countries_iso2", columnNames = {"iso2"}),
        @UniqueConstraint(name = "uk_countries_iso3", columnNames = {"iso3"}),
        @UniqueConstraint(name = "uk_countries_numeric", columnNames = {"numeric_code"})
    },
    indexes = {
        @Index(name = "idx_countries_name", columnList = "country_name"),
        @Index(name = "idx_countries_phone_code", columnList = "phone_code")
    }
)
public class Country extends BaseModel {
    @Column(name = "country_code", nullable = false, length = 3)
    @NotBlank
    @Size(min = 2, max = 3)
    private String countryCode;

    @Column(name = "country_name", nullable = false, length = 120)
    @NotBlank
    @Size(max = 120)
    private String countryName;

    // If Language is an enum, consider @Enumerated(EnumType.STRING)
    @Enumerated(EnumType.STRING)
    private Language countryLanguage; // future: model to be separate reference entity

    @Column(name = "currency", nullable = false, length = 3)
    @NotBlank
    @Pattern(regexp = "^[A-Za-z]{3}$", message = "Currency must be a 3-letter ISO 4217 code")
    private String currency; // ISO 4217 code (e.g., "INR")

    @Column(name = "currency_symbol", length = 8)
    @Size(max = 8)
    private String currencySymbol; // e.g., "₹"
//    private String timeZone;        // IANA ID snapshot (e.g., "Asia/Kolkata")
//    private String timeZoneOffset;  // "+05:30"
    @Column
    private String continent; //Future: model to be separate reference entity
    @Column
    private String iso2;

    @Column(name = "iso3", length = 3)
    @Size(min = 3, max = 3)
    private String iso3;
    @Column(name = "numeric_code")
    private Integer numericCode; //ISO 3166‑1 numeric country code
    private Integer phoneCode;

    @ManyToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(name = "time_zone_id")
    private TimeZone timeZoneRef;

    // One country has many states (inverse side of State.country).
    @OneToMany(mappedBy = "country", fetch = FetchType.LAZY)
    @JsonIgnore
    private List<State> states;

    // Ensure currencySymbol is always in sync with currency code
    public void setCurrency(String code) {
        Currency c = Currency.fromCode(code);
        if (c == null) {
            throw new IllegalArgumentException("Unsupported currency code: " + code);
        }
        this.currency = c.getCurrency();
        this.currencySymbol = c.getSymbol();
    }

    // Convenience setter via enum
    public void setCurrencyEnum(Currency c) {
        if (c == null) {
            this.currency = null;
            this.currencySymbol = null;
        } else {
            this.currency = c.getCurrency();
            this.currencySymbol = c.getSymbol();
        }
    }

/*
    public void applyTimeZone(TimeZone tz) {
        this.timeZoneRef = tz;
        if (tz != null) {
            this.timeZone = tz.getZoneId();
            this.timeZoneOffset = tz.getUtcOffset();
        } else {
            this.timeZone = null;
            this.timeZoneOffset = null;
        }
    }
*/
}
