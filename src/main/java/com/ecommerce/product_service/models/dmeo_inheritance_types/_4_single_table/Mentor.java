package com.ecommerce.product_service.models.dmeo_inheritance_types._4_single_table;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
//Only entity needs to be mentioned as no separate table created with this name
@Entity(name = "4_st_mentor")
//@DiscriminatorValue("mentor")
@DiscriminatorValue("2")
public class Mentor extends User {
    private String companyName;
    private double experience;
    private double avgRating;
}
