package com.ecommerce.product_service.models.dmeo_inheritance_types._2_joined_table;

import jakarta.persistence.Entity;
import jakarta.persistence.PrimaryKeyJoinColumn;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
@Entity(name = "2_jt_instructors")
@PrimaryKeyJoinColumn(name = "id")  //(name = "user_id")
public class Instructor extends User {
    private String companyName;
//    @ManyToMany
//    private String[] expertiseArea;
    private String expertiseArea;

    private double experience;
    private double avgRating;
}
