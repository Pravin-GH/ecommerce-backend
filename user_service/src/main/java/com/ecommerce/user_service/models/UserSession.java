package com.ecommerce.user_service.models;

import com.ecommerce.user_service.dtos.SessionDto;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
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
    @Column(nullable = false)
    private Long userId;
    @Column(nullable = false)
    private String email;
    private Boolean isActive = true;

    public SessionDto toLoginResDto() {
        SessionDto loginResDto = new SessionDto();
        loginResDto.setAccessToken(token);
        loginResDto.setValidBy(validBy);
        return loginResDto;
    }
}
