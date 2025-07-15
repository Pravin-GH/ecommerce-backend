package com.ecommerce.product_service.dmeo_inheritance_types._2_joined_table;

import jakarta.persistence.Entity;
import jakarta.persistence.PrimaryKeyJoinColumn;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
@Entity(name = "2_jt_mentor")
@PrimaryKeyJoinColumn //(name = "user_id")
public class Mentor extends User {
    private String companyName;
    private double experience;
    private double avgRating;
}
