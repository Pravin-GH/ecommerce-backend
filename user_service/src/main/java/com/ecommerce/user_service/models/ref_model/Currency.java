package com.ecommerce.user_service.models.ref_model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;

import java.util.Locale;
import java.util.Objects;

@Getter
public enum Currency {
    INDIAN_RUPEE("INR", "₹"),
    US_DOLLAR("USD", "$"),
    EURO("EUR", "€");

    private final String currency; // ISO 4217 code (e.g., "INR", "USD", "EUR")
    private final String symbol;   // Display symbol

    Currency(String currency, String symbol) {
        this.currency = currency;
        this.symbol = symbol;
    }

    // Serialize enum as its ISO currency code
    @JsonValue
    public String jsonValue() {
        return currency;
    }

    // Accept inbound strings like "inr", "INR", etc. and validate
    @JsonCreator
    public static Currency fromJson(String value) {
        Currency c = fromCode(value);
        if (c == null) {
            throw new IllegalArgumentException("Unsupported currency code: " + value);
        }
        return c;
    }

    public static Currency fromCode(String code) {
        if (code == null) return null;
        for (Currency c : values()) {
            if (c.currency.equalsIgnoreCase(code)) {
                return c;
            }
        }
        return null;
    }

    public static Currency fromSymbol(String sym) {
        if (sym == null) return null;
        for (Currency c : values()) {
            if (c.symbol.equals(sym)) {
                return c;
            }
        }
        return null;
    }

    public static boolean isValidCode(String code) {
        return fromCode(code) != null;
    }

    public static boolean equalsCode(Currency currency, String code) {
        return currency != null && code != null && currency.getCurrency().equalsIgnoreCase(code);
    }
}
