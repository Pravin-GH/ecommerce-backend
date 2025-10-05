package com.ecommerce.user_service.models;

import com.ecommerce.user_service.dtos.SessionDto;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Transient;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
@Entity(name = "user_session")
public class UserSession extends BaseModel {
    @Column(unique = true, nullable = false)
    private String token;

    @Column(nullable = false)
    private Long validBy;

    @Column(nullable = false, name = "user_id")
    private Long userId;

    @Column(nullable = false)
    private Boolean isActive = true;

    @Column(nullable = false, length = 300)
    private String email;


    // Transient (non-persisted) snapshot fields for response only
    @Transient private String firstName;
    @Transient private String lastName;
//    @Transient private String email;
    @Transient private String phone;
    @Transient private String rolesCsv; // e.g. "CUSTOMER,ADMIN"

    public SessionDto toLoginResDto() {
        SessionDto dto = new SessionDto();
        dto.setId(userId);
        dto.setFirstName(firstName);
        dto.setLastName(lastName);
        dto.setEmail(email);
        dto.setPhone(phone);
        dto.setRole(rolesCsv);
        dto.setAccessToken(token);
        dto.setValidBy(validBy);
        return dto;
    }
}
