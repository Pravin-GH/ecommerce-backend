package com.ecommerce.product_service.dmeo_inheritance_types._2_joined_table;

import jakarta.persistence.Entity;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.PrimaryKeyJoinColumn;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
@Entity(name = "2_jt_ta")
@PrimaryKeyJoinColumn //(name = "user_id")
public class TA extends User {
    private int numberOfSessions;
    private double avgRating;
//    @ManyToMany
//    private String[] expertiseArea;
    private String expertiseArea;
}
