package com.ecommerce.product_service.models.dmeo_inheritance_types._3_table_per_class;

import jakarta.persistence.Entity;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
@Entity(name = "3_tpc_instructor")
public class Instructor extends User {
    private String companyName;
    private String[] expertiseArea;
    private double experience;
    private double avgRating;
}
