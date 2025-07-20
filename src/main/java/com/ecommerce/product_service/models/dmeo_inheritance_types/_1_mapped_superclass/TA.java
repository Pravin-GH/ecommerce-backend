package com.ecommerce.product_service.models.dmeo_inheritance_types._1_mapped_superclass;

import jakarta.persistence.Entity;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
@Entity(name = "1_mapped_sc_ta")
public class TA extends User {
    private int numberOfSessions;
    private double avgRating;
    private String[] expertiseArea;
}
