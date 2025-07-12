package com.ecommerce.product_service.models;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class BaseModel {
    private long id;
    private long createdAt;
    private long updatedAt;
}
