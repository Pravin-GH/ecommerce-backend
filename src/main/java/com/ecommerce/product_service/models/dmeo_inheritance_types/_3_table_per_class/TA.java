package com.ecommerce.product_service.models.dmeo_inheritance_types._3_table_per_class;

import jakarta.persistence.Entity;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
@Entity(name = "3_tpc_ta")
public class TA extends User {
    private int numberOfSessions;
    private double avgRating;
    private String[] expertiseArea;
}
