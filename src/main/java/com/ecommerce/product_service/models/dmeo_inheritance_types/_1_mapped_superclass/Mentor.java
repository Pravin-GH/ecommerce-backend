package com.ecommerce.product_service.models.dmeo_inheritance_types._1_mapped_superclass;

import jakarta.persistence.Entity;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
@Entity(name = "1_mapped_sc_mentor")
public class Mentor extends User {
    private String companyName;
    private double experience;
    private double avgRating;
}
