package com.ecommerce.order_service.utils;
import org.springframework.util.StringUtils;

import java.util.*;

public class OrderUtil {

    // Cache of ISO-3166 alpha-2 country codes for fast validation
    private static final Set<String> ISO2_COUNTRIES = new HashSet<>(Arrays.asList(Locale.getISOCountries()));

    // Normalize incoming country code to ISO-3166 alpha-2 (2 letters). Returns null if invalid.
    private String normalizeToIso2(String code) {
        if (!StringUtils.hasText(code)) return null;
        String c = code.trim().toUpperCase(Locale.ROOT);
        if (c.length() == 2) {
            return ISO2_COUNTRIES.contains(c) ? c : null;
        }
        if (c.length() == 3) {
            // Try map alpha-3 to alpha-2
            for (String iso2 : ISO2_COUNTRIES) {
                try {
                    Locale loc = new Locale("", iso2);
                    if (c.equalsIgnoreCase(loc.getISO3Country())) {
                        return iso2;
                    }
                } catch (MissingResourceException ignored) {
                }
            }
            return null;
        }
        return null;
    }

}
