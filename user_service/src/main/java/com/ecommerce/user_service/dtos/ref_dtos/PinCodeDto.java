package com.ecommerce.user_service.dtos.ref_dtos;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class PinCodeDto {
    private Long id;
    private String code;
    private String area;

    // Relation IDs
    private Long cityId;
}

