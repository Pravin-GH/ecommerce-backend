package com.ecommerce.user_service.dtos.ref_dtos;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class StateDto {
    private Long id;
    private String name;
    private String stateCode;
    private String isoCode;

    // Relation ID (linking)
    private Long countryId;

    // Optional expanded object (avoid extra client call)
//    private CountryDto country;
}
