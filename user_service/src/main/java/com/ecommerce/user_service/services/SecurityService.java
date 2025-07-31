package com.ecommerce.user_service.services;

import com.ecommerce.user_service.exceptions.InvalidCredentialsException;
import com.ecommerce.user_service.exceptions.UserNotFoundException;
import com.ecommerce.user_service.models.User;
import com.ecommerce.user_service.models.UserSession;

public interface SecurityService {
    UserSession login(User User) throws UserNotFoundException, InvalidCredentialsException;
    void logout(String token) throws InvalidCredentialsException;
    boolean validateToken(String token) throws InvalidCredentialsException;
    UserSession getUserSessionByToken(String token) throws InvalidCredentialsException;
    UserSession getUserSessionByEmail(String email) throws UserNotFoundException;
}
