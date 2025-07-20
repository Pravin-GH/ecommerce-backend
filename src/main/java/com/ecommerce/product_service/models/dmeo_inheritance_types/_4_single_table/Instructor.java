package com.ecommerce.product_service.models.dmeo_inheritance_types._4_single_table;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
//Only entity needs to be mentioned as no separate table created with this name
@Entity(name = "4_st_instructor")
//@DiscriminatorValue("instructor")
@DiscriminatorValue("3")
public class Instructor extends User {
    private String companyName;
    private String[] expertiseArea;
    private double experience;
    private double avgRating;
}
