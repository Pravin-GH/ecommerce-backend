package com.ecommerce.user_service.services;

import com.ecommerce.user_service.exceptions.InvalidCredentialsException;
import com.ecommerce.user_service.exceptions.InvalidUserDetailsException;
import com.ecommerce.user_service.exceptions.UserAlreadyExistsException;
import com.ecommerce.user_service.exceptions.UserNotFoundException;
import com.ecommerce.user_service.models.User;
import com.ecommerce.user_service.models.UserSession;

public interface UserService {
     User addUser(User user) throws UserAlreadyExistsException, UserNotFoundException, InvalidUserDetailsException;
     UserSession login(String email, String password) throws UserNotFoundException, InvalidCredentialsException;
     void logout(String token) throws InvalidCredentialsException;
     User updateUser(User user) throws UserNotFoundException, InvalidUserDetailsException;
     User replaceUser(User user) throws UserNotFoundException, InvalidUserDetailsException;
     User deactivateUser(User user) throws UserNotFoundException;
     User reactivateUser(User user) throws UserNotFoundException;
//     User softDeleteUser(User user) throws UserNotFoundException;
}
