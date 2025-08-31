package com.ecommerce.user_service.dtos.ref_dtos;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Minimal country representation for picklists.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RefCountryDto {
    private Long id;
    private String name;
    private String code;
}

