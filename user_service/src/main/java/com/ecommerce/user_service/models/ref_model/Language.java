package com.ecommerce.user_service.models.ref_model;

import lombok.Getter;

@Getter
public enum Language {
    ENGLISH("ENGLISH"),
    HINDI("HINDI");

    private final String language;

    Language(String language) {
        this.language = language;
    }
}
