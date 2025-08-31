package com.ecommerce.user_service.dtos.ref_dtos;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class CityDto {
    private Long id;
    private String name;

    // Relation ID (linking)
    private Long stateId;

    // Optional expanded object (avoid extra client call)
//    private StateDto state;
}
